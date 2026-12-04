package io.github.d1nooo.tts;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"tts.api.auth-token=test-upstream", "tts.web.secret=test-client",
                "tts.rate-limit.enabled=false", "tts.streaming.max-concurrent=1"})
class TtsMp3StreamingTests {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final byte[] FIRST = "first-audio-chunk".getBytes(StandardCharsets.UTF_8);
    private static final byte[] TAIL = "remaining-audio".getBytes(StandardCharsets.UTF_8);
    private static final HttpServer UPSTREAM = startUpstream();
    private static final AtomicReference<CountDownLatch> GATE = new AtomicReference<>();
    private static final AtomicReference<JsonNode> LAST_REQUEST = new AtomicReference<>();

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void configureUpstream(DynamicPropertyRegistry registry) {
        registry.add("tts.api.base-url", () -> "http://127.0.0.1:" + UPSTREAM.getAddress().getPort() + "/v1");
    }

    @AfterAll
    static void stopUpstream() {
        UPSTREAM.stop(0);
    }

    @Test
    void deliversFirstBytesBeforeUpstreamFinishesAndReleasesTheSlot() throws Exception {
        CountDownLatch allowTail = new CountDownLatch(1);
        GATE.set(allowTail);
        HttpURLConnection connection = post("held-response", "mp3", "audio");
        try {
            assertEquals(200, connection.getResponseCode());
            assertEquals("audio/mpeg", connection.getContentType());
            assertEquals("no", connection.getHeaderField("X-Accel-Buffering"));
            assertNull(connection.getHeaderField("Content-Length"));
            try (var input = connection.getInputStream()) {
                // The upstream cannot finish before this test releases the latch.
                assertArrayEquals(FIRST, input.readNBytes(FIRST.length));
                JsonNode upstream = LAST_REQUEST.get();
                assertTrue(upstream.path("stream").asBoolean());
                assertEquals(44100, upstream.path("sample_rate").asInt());
                assertFalse(upstream.has("stream_format"));

                HttpURLConnection second = post("busy", "mp3", "audio");
                try {
                    assertEquals(503, second.getResponseCode());
                    assertEquals("service_unavailable",
                            JSON.readTree(second.getErrorStream()).path("error").path("code").asText());
                } finally {
                    second.disconnect();
                }

                allowTail.countDown();
                assertArrayEquals(TAIL, input.readAllBytes());
            }
        } finally {
            allowTail.countDown();
            GATE.set(null);
            connection.disconnect();
        }

        HttpURLConnection after = post("after", "mp3", "audio");
        try {
            assertEquals(200, after.getResponseCode());
            try (var input = after.getInputStream()) {
                assertArrayEquals(combined(), input.readAllBytes());
            }
        } finally {
            after.disconnect();
        }
    }

    @Test
    void keepsTheBufferedDownloadWhenNotRequested() throws Exception {
        HttpURLConnection connection = post("buffered", "mp3", null);
        try {
            assertEquals(200, connection.getResponseCode());
            assertEquals(combined().length, connection.getContentLength());
            assertNull(connection.getHeaderField("X-Accel-Buffering"));
            try (var input = connection.getInputStream()) {
                assertArrayEquals(combined(), input.readAllBytes());
            }
        } finally {
            connection.disconnect();
        }
    }

    @Test
    void rejectsSseAndNonMp3BeforeCallingTheProvider() throws Exception {
        for (String[] entry : new String[][]{{"mp3", "sse"}, {"wav", "audio"}}) {
            HttpURLConnection connection = post("unsupported", entry[0], entry[1]);
            try {
                assertEquals(400, connection.getResponseCode());
                assertEquals("invalid_parameter",
                        JSON.readTree(connection.getErrorStream()).path("error").path("code").asText());
            } finally {
                connection.disconnect();
            }
        }
    }

    @Test
    void upstreamErrorsStayJsonAndDoNotExposeTheUpstreamBody() throws Exception {
        HttpURLConnection connection = post("fail", "mp3", "audio");
        try {
            assertEquals(502, connection.getResponseCode());
            assertTrue(connection.getContentType().startsWith("application/json"));
            assertFalse(new String(connection.getErrorStream().readAllBytes(), StandardCharsets.UTF_8)
                    .contains("private-upstream-text"));
        } finally {
            connection.disconnect();
        }
    }

    @Test
    void disabledAzureAliasDoesNotFallBackToSiliconFlow() throws Exception {
        JsonNode before = LAST_REQUEST.get();
        for (String streamFormat : new String[]{null, "audio"}) {
            HttpURLConnection connection = post("azure-speech", "must-not-forward", "mp3", streamFormat);
            try {
                assertEquals(503, connection.getResponseCode());
                assertEquals("service_unavailable",
                        JSON.readTree(connection.getErrorStream()).path("error").path("code").asText());
            } finally {
                connection.disconnect();
            }
        }
        assertSame(before, LAST_REQUEST.get());
    }

    private HttpURLConnection post(String input, String format, String streamFormat) throws IOException {
        return post(null, input, format, streamFormat);
    }

    private HttpURLConnection post(String model, String input, String format, String streamFormat) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) URI.create(
                "http://127.0.0.1:" + port + "/v1/audio/speech").toURL().openConnection();
        connection.setConnectTimeout(3000);
        connection.setReadTimeout(4000);
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Authorization", "Bearer test-client");
        connection.setDoOutput(true);
        var body = JSON.createObjectNode().put("input", input).put("voice", "alex").put("response_format", format);
        if (model != null) {
            body.put("model", model);
        }
        if (streamFormat != null) {
            body.put("stream_format", streamFormat);
        }
        try (var output = connection.getOutputStream()) {
            JSON.writeValue(output, body);
        }
        return connection;
    }

    private static byte[] combined() {
        byte[] result = new byte[FIRST.length + TAIL.length];
        System.arraycopy(FIRST, 0, result, 0, FIRST.length);
        System.arraycopy(TAIL, 0, result, FIRST.length, TAIL.length);
        return result;
    }

    private static HttpServer startUpstream() {
        try {
            HttpServer upstream = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            upstream.createContext("/v1/audio/speech", exchange -> {
                try (exchange) {
                    JsonNode request = JSON.readTree(exchange.getRequestBody());
                    LAST_REQUEST.set(request);
                    String input = request.path("input").asText();
                    if ("fail".equals(input)) {
                        exchange.getResponseHeaders().set("Content-Type", "application/json");
                        exchange.sendResponseHeaders(503, 0);
                        exchange.getResponseBody().write("{\"private-upstream-text\":true}".getBytes(StandardCharsets.UTF_8));
                        return;
                    }
                    exchange.getResponseHeaders().set("Content-Type", "audio/mpeg");
                    exchange.sendResponseHeaders(200, 0);
                    var output = exchange.getResponseBody();
                    output.write(FIRST);
                    output.flush();
                    CountDownLatch gate = GATE.get();
                    if ("held-response".equals(input) && gate != null && !gate.await(8, TimeUnit.SECONDS)) {
                        return;
                    }
                    output.write(TAIL);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            });
            upstream.start();
            return upstream;
        } catch (IOException ex) {
            throw new IllegalStateException("Could not start test upstream", ex);
        }
    }
}
