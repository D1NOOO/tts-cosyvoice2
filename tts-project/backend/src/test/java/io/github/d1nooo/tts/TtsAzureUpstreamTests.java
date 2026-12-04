package io.github.d1nooo.tts;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import okhttp3.OkHttpClient;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"tts.api.auth-token=test-upstream", "tts.web.secret=test-client", "tts.rate-limit.enabled=false",
                "tts.azure-upstream.enabled=true", "tts.azure-upstream.region=eastasia",
                "tts.azure-upstream.key=azure-test-key"})
class TtsAzureUpstreamTests {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final byte[] MP3 = fixture("mp3");
    private static final byte[] WAV = fixture("wav");
    private static final int FRAME = 288; // 96 kbps MPEG-2 Layer III at 24 kHz.
    private static final AtomicReference<CountDownLatch> HOLD = new AtomicReference<>();
    private static final AtomicReference<Captured> AZURE = new AtomicReference<>();
    private static final AtomicReference<String> SILICON = new AtomicReference<>();
    private static final HttpServer STUB = start();
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    @LocalServerPort
    private int port;

    @TestConfiguration
    static class OverrideHttpClient {
        @Bean
        @Primary
        OkHttpClient routedTestClient() {
            return new OkHttpClient.Builder().addInterceptor(chain -> {
                var r = chain.request();
                if ("eastasia.tts.speech.microsoft.com".equals(r.url().host())) {
                    r = r.newBuilder().url("http://127.0.0.1:" + STUB.getAddress().getPort()
                            + r.url().encodedPath()).build();
                }
                return chain.proceed(r);
            }).build();
        }
    }

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry registry) {
        registry.add("tts.api.base-url", () -> "http://127.0.0.1:" + STUB.getAddress().getPort() + "/v1");
    }

    @AfterAll
    static void stop() {
        STUB.stop(0);
    }

    @Test
    void sameApiRoutesBothProvidersAndUsesProviderSpecificSampleRates() throws Exception {
        var azure = client.send(post("azure-speech", "你好 <世界> &", "mp3", "audio", null),
                HttpResponse.BodyHandlers.ofByteArray());
        assertEquals(200, azure.statusCode());
        assertEquals("24000", azure.headers().firstValue("X-Audio-Sample-Rate").orElseThrow());
        assertArrayEquals(MP3, azure.body());
        assertEquals("azure-test-key", AZURE.get().key());
        assertEquals("audio-24khz-96kbitrate-mono-mp3", AZURE.get().format());
        assertTrue(AZURE.get().body().contains("xml:lang=\"zh-CN\""));
        assertTrue(AZURE.get().body().contains("你好 &lt;世界&gt; &amp;"));
        var silicon = client.send(post(null, "你好", "mp3", "audio", null), HttpResponse.BodyHandlers.ofByteArray());
        assertEquals(200, silicon.statusCode());
        assertEquals(44100, JSON.readTree(SILICON.get()).get("sample_rate").asInt());
        assertEquals("FunAudioLLM/CosyVoice2-0.5B", JSON.readTree(SILICON.get()).get("model").asText());
        assertEquals(400, client.send(post("azure-speech", "你好", "mp3", "audio", 44100),
                HttpResponse.BodyHandlers.discarding()).statusCode());
    }

    @Test
    void azureSendsFirstCompleteFrameBeforeUpstreamFinishes() throws Exception {
        var latch = new CountDownLatch(1);
        HOLD.set(latch);
        try {
            var response = client.send(post("azure-speech", "hold", "mp3", "audio", null),
                    HttpResponse.BodyHandlers.ofInputStream());
            assertEquals(200, response.statusCode());
            try (var input = response.body()) {
                byte[] first = org.junit.jupiter.api.Assertions.assertTimeoutPreemptively(Duration.ofSeconds(3),
                        () -> input.readNBytes(FRAME));
                assertArrayEquals(java.util.Arrays.copyOf(MP3, FRAME), first);
                latch.countDown();
                assertArrayEquals(java.util.Arrays.copyOfRange(MP3, FRAME, MP3.length), input.readAllBytes());
            }
        } finally {
            latch.countDown();
            HOLD.set(null);
        }
    }

    @Test
    void rejectsEmptyAndDisguisedAudioBeforeHeadersOnBothProviders() throws Exception {
        for (String model : new String[]{"azure-speech", null}) {
            assertJson502(model, "empty", "mp3", "audio", null);
            assertJson502(model, "empty", "mp3", null, null);
            assertJson502(model, "mismatch", "wav", null, null);
        }
        assertJson502("azure-speech", "wrong-rate", "mp3", "audio", 16000);
        assertJson502("azure-speech", "short", "mp3", "audio", null);
    }

    @Test
    void preservesDecodableBufferedWavAndAdvertisesEnabledAlias() throws Exception {
        for (String model : new String[]{"azure-speech", null}) {
            var audio = client.send(post(model, "valid", "wav", null, null), HttpResponse.BodyHandlers.ofByteArray());
            assertEquals(200, audio.statusCode());
            assertEquals("audio/wav", audio.headers().firstValue("Content-Type").orElseThrow());
            assertArrayEquals(WAV, audio.body());
        }
        var models = HttpRequest.newBuilder(uri("/v1/models")).header("Authorization", "Bearer test-client").build();
        assertTrue(client.send(models, HttpResponse.BodyHandlers.ofString()).body().contains("azure-speech"));
    }

    private void assertJson502(String model, String input, String format, String stream, Integer rate) throws Exception {
        var bad = client.send(post(model, input, format, stream, rate), HttpResponse.BodyHandlers.ofString());
        assertEquals(502, bad.statusCode(), bad.body());
        assertTrue(bad.headers().firstValue("Content-Type").orElseThrow().startsWith("application/json"));
    }

    private HttpRequest post(String model, String input, String format, String stream, Integer rate) {
        var json = JSON.createObjectNode().put("input", input)
                .put("voice", model == null ? "alex" : "zh-CN-XiaoxiaoNeural").put("response_format", format);
        if (model != null) json.put("model", model);
        if (stream != null) json.put("stream_format", stream);
        if (rate != null) json.put("sample_rate", rate);
        return HttpRequest.newBuilder(uri("/v1/audio/speech")).timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json").header("Authorization", "Bearer test-client")
                .POST(HttpRequest.BodyPublishers.ofString(json.toString())).build();
    }

    private URI uri(String path) {
        return URI.create("http://127.0.0.1:" + port + path);
    }

    private static byte[] fixture(String type) {
        try (var input = TtsAzureUpstreamTests.class.getResourceAsStream("/audio/tone-24k." + type)) {
            return input.readAllBytes();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static HttpServer start() {
        try {
            var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            for (var entry : Map.of("/v1/audio/speech", false, "/cognitiveservices/v1", true).entrySet()) {
                server.createContext(entry.getKey(), exchange -> {
                    try (exchange) {
                        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                        boolean azure = entry.getValue();
                        String format = exchange.getRequestHeaders().getFirst("X-Microsoft-OutputFormat");
                        if (azure) {
                            AZURE.set(new Captured(exchange.getRequestHeaders().getFirst("Ocp-Apim-Subscription-Key"), format, body));
                        } else {
                            SILICON.set(body);
                        }
                        boolean wav = azure ? format.startsWith("riff") : "wav".equals(JSON.readTree(body).get("response_format").asText());
                        exchange.getResponseHeaders().set("Content-Type", wav ? "audio/wav" : "audio/mpeg");
                        exchange.sendResponseHeaders(200, body.contains("empty") ? -1 : 0);
                        if (body.contains("empty")) return;
                        var output = exchange.getResponseBody();
                        byte[] fixture = wav && !body.contains("mismatch") ? WAV : MP3;
                        if (body.contains("short")) {
                            output.write(fixture, 0, 8);
                        } else if (body.contains("hold")) {
                            output.write(fixture, 0, FRAME);
                            output.flush();
                            if (HOLD.get().await(8, TimeUnit.SECONDS)) {
                                output.write(fixture, FRAME, fixture.length - FRAME);
                            }
                        } else {
                            output.write(fixture);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
            server.start();
            return server;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private record Captured(String key, String format, String body) {}
}
