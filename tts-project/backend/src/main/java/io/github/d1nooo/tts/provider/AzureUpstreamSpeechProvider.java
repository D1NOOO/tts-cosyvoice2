package io.github.d1nooo.tts.provider;

import io.github.d1nooo.tts.dto.TtsRequest;
import io.github.d1nooo.tts.exception.TtsApiException;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.util.Locale;

@Component
public class AzureUpstreamSpeechProvider implements SpeechProvider {
    private final OkHttpClient client;
    private final boolean enabled;
    private final String endpoint;
    private final String key;

    public AzureUpstreamSpeechProvider(OkHttpClient client,
                                       @Value("${tts.azure-upstream.enabled:false}") boolean enabled,
                                       @Value("${tts.azure-upstream.region:}") String region,
                                       @Value("${tts.azure-upstream.key:}") String key) {
        this.client = client.newBuilder().followRedirects(false).followSslRedirects(false).build();
        this.enabled = enabled;
        if (enabled && (!region.matches("[a-z][a-z0-9]{1,39}") || key.isBlank())) {
            throw new IllegalArgumentException("Enabled Azure Speech upstream requires a valid region and a key");
        }
        this.endpoint = "https://" + region + ".tts.speech.microsoft.com/cognitiveservices/v1";
        this.key = key;
    }

    public boolean enabled() {
        return enabled;
    }

    @Override
    public Audio open(TtsRequest request) throws IOException {
        String outputFormat = outputFormat(request);
        Request upstream = new Request.Builder()
                .url(endpoint)
                .header("Ocp-Apim-Subscription-Key", key)
                .header("X-Microsoft-OutputFormat", outputFormat)
                .header("User-Agent", "tts-cosyvoice2")
                .post(RequestBody.create(ssml(request), MediaType.get("application/ssml+xml; charset=utf-8")))
                .build();
        Response response = client.newCall(upstream).execute();
        if (!response.isSuccessful()) {
            int status = response.code();
            response.close();
            throw new TtsApiException("Azure Speech upstream returned HTTP " + status,
                    status == 429 || status == 503 ? status : 502, "");
        }
        ResponseBody body = response.body();
        MediaType type = body == null ? null : body.contentType();
        if (body == null || (type != null && !"audio".equals(type.type())
                && !"application/octet-stream".equals(type.toString()))) {
            response.close();
            throw new TtsApiException("Azure Speech did not return audio", 502, "");
        }
        try {
            InputStream input = SpeechAudioValidation.validateAzurePrefix(body.byteStream(), request);
            return new Audio() {
                @Override
                public InputStream input() {
                    return input;
                }

                @Override
                public void close() {
                    response.close();
                }
            };
        } catch (IOException | RuntimeException e) {
            response.close();
            throw e;
        }
    }

    private static String outputFormat(TtsRequest request) {
        if (!Integer.valueOf(1).equals(request.getChannels()) || !Integer.valueOf(16).equals(request.getBitDepth())) {
            throw new IllegalArgumentException("Azure Speech requires channels=1 and bit_depth=16");
        }
        if (request.getGain() != null && request.getGain() != 0.0) {
            throw new IllegalArgumentException("Azure Speech does not support gain on this gateway");
        }
        int rate = request.getSampleRate();
        return switch (request.getResponseFormat().toLowerCase(Locale.ROOT)) {
            case "mp3" -> switch (rate) {
                case 16000 -> "audio-16khz-64kbitrate-mono-mp3";
                case 24000 -> "audio-24khz-96kbitrate-mono-mp3";
                case 48000 -> "audio-48khz-192kbitrate-mono-mp3";
                default -> throw new IllegalArgumentException("Azure MP3 supports sample_rate 16000, 24000 or 48000");
            };
            case "wav" -> switch (rate) {
                case 16000 -> "riff-16khz-16bit-mono-pcm";
                case 24000 -> "riff-24khz-16bit-mono-pcm";
                case 48000 -> "riff-48khz-16bit-mono-pcm";
                default -> throw new IllegalArgumentException("Azure WAV supports sample_rate 16000, 24000 or 48000");
            };
            default -> throw new IllegalArgumentException("Azure Speech supports response_format mp3 or wav");
        };
    }

    private static String ssml(TtsRequest request) {
        String voice = request.getVoice();
        if (voice == null || !voice.matches("[a-zA-Z]{2,3}-[a-zA-Z]{2,8}-[a-zA-Z0-9-]{1,100}")) {
            throw new IllegalArgumentException("Azure Speech requires a voice name such as zh-CN-XiaoxiaoNeural");
        }
        double speed = request.getSpeed();
        if (!Double.isFinite(speed) || speed < 0.5 || speed > 2.0) {
            throw new IllegalArgumentException("Azure Speech speed must be between 0.5 and 2.0");
        }
        String input = request.getInput();
        if (input.codePoints().anyMatch(cp -> !(cp == 9 || cp == 10 || cp == 13
                || (cp >= 0x20 && cp <= 0xD7FF) || (cp >= 0xE000 && cp <= 0xFFFD)
                || (cp >= 0x10000 && cp <= 0x10FFFF)))) {
            throw new IllegalArgumentException("Input contains characters not allowed in SSML");
        }
        try {
            StringWriter output = new StringWriter();
            XMLStreamWriter xml = XMLOutputFactory.newFactory().createXMLStreamWriter(output);
            xml.writeStartElement("speak");
            xml.writeDefaultNamespace("http://www.w3.org/2001/10/synthesis");
            xml.writeAttribute("version", "1.0");
            xml.writeAttribute("xml", "http://www.w3.org/XML/1998/namespace", "lang",
                    voice.replaceFirst("^([a-zA-Z]{2,3}-[a-zA-Z]{2,8})-.*$", "$1"));
            xml.writeStartElement("voice");
            xml.writeAttribute("name", voice);
            xml.writeStartElement("prosody");
            xml.writeAttribute("rate", String.format(Locale.ROOT, "%+.2f%%", (speed - 1.0) * 100.0));
            xml.writeCharacters(input);
            xml.writeEndElement();
            xml.writeEndElement();
            xml.writeEndElement();
            xml.close();
            return output.toString();
        } catch (XMLStreamException e) {
            throw new IllegalArgumentException("Unable to encode input as SSML", e);
        }
    }
}
