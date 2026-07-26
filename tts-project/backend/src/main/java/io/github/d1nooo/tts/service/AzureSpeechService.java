package io.github.d1nooo.tts.service;

import io.github.d1nooo.tts.dto.AzureVoiceInfo;
import io.github.d1nooo.tts.dto.StandardTtsRequest;
import io.github.d1nooo.tts.dto.VoiceDto;
import io.github.d1nooo.tts.dto.VoiceListResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Translates Azure Speech REST API requests (SSML bodies and
 * {@code X-Microsoft-OutputFormat} values) into the gateway's internal TTS requests.
 */
@Service
public class AzureSpeechService {

    private static final Logger logger = LoggerFactory.getLogger(AzureSpeechService.class);

    /** Default output format applied when the X-Microsoft-OutputFormat header is absent (matches Azure). */
    public static final String DEFAULT_OUTPUT_FORMAT = "riff-24khz-16bit-mono-pcm";

    private static final double MIN_SPEED = 0.25;
    private static final double MAX_SPEED = 4.0;

    private static final Map<String, Double> NAMED_RATES = Map.of(
            "x-slow", 0.5,
            "slow", 0.75,
            "medium", 1.0,
            "default", 1.0,
            "fast", 1.5,
            "x-fast", 2.0);

    /** Built-in CosyVoice2 voices, keyed by short name, with their documented gender. */
    private static final Map<String, String> BUILTIN_VOICES = new LinkedHashMap<>();

    static {
        BUILTIN_VOICES.put("alex", "Male");
        BUILTIN_VOICES.put("benjamin", "Male");
        BUILTIN_VOICES.put("charles", "Male");
        BUILTIN_VOICES.put("david", "Male");
        BUILTIN_VOICES.put("anna", "Female");
        BUILTIN_VOICES.put("bella", "Female");
        BUILTIN_VOICES.put("claire", "Female");
        BUILTIN_VOICES.put("diana", "Female");
    }

    private static final Map<String, AudioFormat> OUTPUT_FORMATS = buildOutputFormats();

    private final TtsService ttsService;
    private final String defaultVoice;
    private final String defaultModel;

    public AzureSpeechService(TtsService ttsService,
                              @Value("${tts.azure.default-voice:FunAudioLLM/CosyVoice2-0.5B:alex}") String defaultVoice,
                              @Value("${tts.api.default-model:FunAudioLLM/CosyVoice2-0.5B}") String defaultModel) {
        this.ttsService = ttsService;
        this.defaultVoice = defaultVoice;
        this.defaultModel = defaultModel;
    }

    /** Parsed synthesis parameters extracted from an SSML document. */
    public record SynthesisInput(String voiceName, String text, double speed) {
    }

    /** Internal audio parameters mapped from an Azure output format identifier. */
    public record AudioFormat(String responseFormat, int sampleRate, String contentType) {
    }

    /**
     * Synthesizes speech for a parsed SSML request using the given output format.
     */
    public byte[] synthesize(SynthesisInput input, AudioFormat format) {
        StandardTtsRequest request = new StandardTtsRequest(defaultModel, input.text(), resolveVoice(input.voiceName()));
        request.setResponseFormat(format.responseFormat());
        request.setSampleRate(format.sampleRate());
        request.setSpeed(input.speed());
        StandardTtsRequest resolved = ttsService.resolveStandardRequest(request);
        return ttsService.generateSpeechStandard(resolved);
    }

    /**
     * Parses an Azure TTS SSML document and extracts voice name, text and speaking rate.
     *
     * @throws IllegalArgumentException if the body is not valid SSML or has no {@code <voice>} element
     */
    public SynthesisInput parseSsml(String body) {
        if (body == null || body.trim().isEmpty()) {
            throw new IllegalArgumentException("Request body must contain an SSML document");
        }

        Document document;
        try {
            DocumentBuilder builder = createHardenedDocumentBuilder();
            document = builder.parse(new InputSource(new StringReader(body)));
        } catch (SAXException | IOException e) {
            throw new IllegalArgumentException("Request body is not valid SSML: " + e.getMessage(), e);
        }

        Element root = document.getDocumentElement();
        if (root == null || !"speak".equals(localName(root))) {
            throw new IllegalArgumentException("SSML root element must be <speak>");
        }

        Element voiceElement = firstDescendant(root, "voice");
        if (voiceElement == null) {
            throw new IllegalArgumentException("SSML must contain a <voice> element");
        }

        String voiceName = voiceElement.getAttribute("name").trim();
        String text = voiceElement.getTextContent() != null ? voiceElement.getTextContent().trim() : "";
        if (text.isEmpty()) {
            throw new IllegalArgumentException("SSML <voice> element contains no text");
        }

        double speed = 1.0;
        Element prosody = firstDescendant(voiceElement, "prosody");
        if (prosody != null && prosody.hasAttribute("rate")) {
            speed = parseRate(prosody.getAttribute("rate"));
        }

        return new SynthesisInput(voiceName, text, speed);
    }

    /**
     * Maps an Azure {@code X-Microsoft-OutputFormat} value to internal audio parameters.
     * A blank value falls back to {@link #DEFAULT_OUTPUT_FORMAT}.
     *
     * @throws IllegalArgumentException if the format is not supported
     */
    public AudioFormat resolveOutputFormat(String outputFormat) {
        String key = (outputFormat == null || outputFormat.trim().isEmpty())
                ? DEFAULT_OUTPUT_FORMAT
                : outputFormat.trim().toLowerCase(Locale.ROOT);
        AudioFormat format = OUTPUT_FORMATS.get(key);
        if (format == null) {
            throw new IllegalArgumentException("Unsupported X-Microsoft-OutputFormat: " + outputFormat);
        }
        return format;
    }

    /**
     * Builds the Azure-format voices list: built-in CosyVoice2 voices plus any
     * custom voices uploaded to the upstream provider.
     */
    public List<AzureVoiceInfo> listVoices() {
        List<AzureVoiceInfo> voices = new ArrayList<>();

        for (Map.Entry<String, String> builtin : BUILTIN_VOICES.entrySet()) {
            String shortName = builtin.getKey();
            voices.add(new AzureVoiceInfo(
                    defaultModel + ":" + shortName,
                    capitalize(shortName),
                    capitalize(shortName),
                    shortName,
                    builtin.getValue(),
                    "zh-CN",
                    "Chinese (Mainland)",
                    "24000",
                    "Neural",
                    "GA"));
        }

        try {
            VoiceListResponse upstream = ttsService.getVoiceList();
            if (upstream.getResult() != null) {
                for (VoiceDto custom : upstream.getResult()) {
                    String displayName = custom.getCustomName() != null ? custom.getCustomName() : "Custom Voice";
                    voices.add(new AzureVoiceInfo(
                            custom.getUri(),
                            displayName,
                            displayName,
                            displayName,
                            "Neutral",
                            "zh-CN",
                            "Chinese (Mainland)",
                            "24000",
                            "CustomNeural",
                            "GA"));
                }
            }
        } catch (Exception e) {
            logger.warn("Could not fetch custom voices from upstream, returning built-in voices only: {}",
                    e.getMessage());
        }

        return voices;
    }

    /**
     * Resolves an SSML voice name to a voice reference accepted by the upstream API.
     * Resolution order: built-in short name, full upstream reference, uploaded custom
     * voice (by name), then the configured default voice.
     */
    String resolveVoice(String voiceName) {
        if (voiceName == null || voiceName.trim().isEmpty()) {
            return defaultVoice;
        }
        String name = voiceName.trim();

        String builtinKey = name.toLowerCase(Locale.ROOT);
        if (BUILTIN_VOICES.containsKey(builtinKey)) {
            return defaultModel + ":" + builtinKey;
        }

        // Already a full upstream reference: a custom voice URI ("speech:...") or "model:voice".
        if (name.startsWith("speech:") || (name.contains("/") && name.contains(":"))) {
            return name;
        }

        try {
            VoiceListResponse upstream = ttsService.getVoiceList();
            if (upstream.getResult() != null) {
                for (VoiceDto custom : upstream.getResult()) {
                    if (name.equalsIgnoreCase(custom.getCustomName()) || name.equals(custom.getUri())) {
                        return custom.getUri();
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("Could not resolve voice '{}' against upstream voice list: {}", name, e.getMessage());
        }

        logger.info("Voice '{}' not found, falling back to default voice", name);
        return defaultVoice;
    }

    /**
     * Parses an SSML prosody rate value: named rates ("fast"), percentage deltas
     * ("+20.00%", "-30%") or bare multipliers ("1.5"). The result is clamped to the
     * range supported by the upstream API.
     */
    double parseRate(String rate) {
        if (rate == null || rate.trim().isEmpty()) {
            return 1.0;
        }
        String value = rate.trim().toLowerCase(Locale.ROOT);

        Double named = NAMED_RATES.get(value);
        if (named != null) {
            return named;
        }

        try {
            double speed;
            if (value.endsWith("%")) {
                double percent = Double.parseDouble(value.substring(0, value.length() - 1));
                speed = 1.0 + percent / 100.0;
            } else {
                speed = Double.parseDouble(value);
            }
            return Math.min(MAX_SPEED, Math.max(MIN_SPEED, speed));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid prosody rate: " + rate, e);
        }
    }

    private static DocumentBuilder createHardenedDocumentBuilder() {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            // Prevent XXE: no DOCTYPE, no external entities, no XInclude.
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            factory.setNamespaceAware(true);
            return factory.newDocumentBuilder();
        } catch (ParserConfigurationException e) {
            throw new IllegalStateException("Unable to configure XML parser", e);
        }
    }

    private static Element firstDescendant(Element parent, String localName) {
        NodeList all = parent.getElementsByTagName("*");
        for (int i = 0; i < all.getLength(); i++) {
            Element element = (Element) all.item(i);
            if (localName.equals(localName(element))) {
                return element;
            }
        }
        return null;
    }

    private static String localName(Element element) {
        return element.getLocalName() != null ? element.getLocalName() : element.getTagName();
    }

    private static String capitalize(String value) {
        return value.isEmpty() ? value : Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }

    private static Map<String, AudioFormat> buildOutputFormats() {
        Map<String, AudioFormat> formats = new LinkedHashMap<>();

        // MP3
        formats.put("audio-16khz-32kbitrate-mono-mp3", new AudioFormat("mp3", 16000, "audio/mpeg"));
        formats.put("audio-16khz-64kbitrate-mono-mp3", new AudioFormat("mp3", 16000, "audio/mpeg"));
        formats.put("audio-16khz-128kbitrate-mono-mp3", new AudioFormat("mp3", 16000, "audio/mpeg"));
        formats.put("audio-24khz-48kbitrate-mono-mp3", new AudioFormat("mp3", 24000, "audio/mpeg"));
        formats.put("audio-24khz-96kbitrate-mono-mp3", new AudioFormat("mp3", 24000, "audio/mpeg"));
        formats.put("audio-24khz-160kbitrate-mono-mp3", new AudioFormat("mp3", 24000, "audio/mpeg"));
        formats.put("audio-48khz-96kbitrate-mono-mp3", new AudioFormat("mp3", 48000, "audio/mpeg"));
        formats.put("audio-48khz-192kbitrate-mono-mp3", new AudioFormat("mp3", 48000, "audio/mpeg"));

        // WAV (RIFF)
        formats.put("riff-8khz-16bit-mono-pcm", new AudioFormat("wav", 8000, "audio/wav"));
        formats.put("riff-16khz-16bit-mono-pcm", new AudioFormat("wav", 16000, "audio/wav"));
        formats.put("riff-24khz-16bit-mono-pcm", new AudioFormat("wav", 24000, "audio/wav"));
        formats.put("riff-44100hz-16bit-mono-pcm", new AudioFormat("wav", 44100, "audio/wav"));
        formats.put("riff-48khz-16bit-mono-pcm", new AudioFormat("wav", 48000, "audio/wav"));

        // Raw PCM
        formats.put("raw-8khz-16bit-mono-pcm", new AudioFormat("pcm", 8000, "audio/pcm"));
        formats.put("raw-16khz-16bit-mono-pcm", new AudioFormat("pcm", 16000, "audio/pcm"));
        formats.put("raw-24khz-16bit-mono-pcm", new AudioFormat("pcm", 24000, "audio/pcm"));
        formats.put("raw-44100hz-16bit-mono-pcm", new AudioFormat("pcm", 44100, "audio/pcm"));
        formats.put("raw-48khz-16bit-mono-pcm", new AudioFormat("pcm", 48000, "audio/pcm"));

        // Opus
        formats.put("ogg-16khz-16bit-mono-opus", new AudioFormat("opus", 16000, "audio/ogg"));
        formats.put("ogg-24khz-16bit-mono-opus", new AudioFormat("opus", 24000, "audio/ogg"));
        formats.put("ogg-48khz-16bit-mono-opus", new AudioFormat("opus", 48000, "audio/ogg"));
        formats.put("audio-16khz-16bit-mono-opus", new AudioFormat("opus", 16000, "audio/opus"));
        formats.put("audio-24khz-16bit-mono-opus", new AudioFormat("opus", 24000, "audio/opus"));

        return formats;
    }
}
