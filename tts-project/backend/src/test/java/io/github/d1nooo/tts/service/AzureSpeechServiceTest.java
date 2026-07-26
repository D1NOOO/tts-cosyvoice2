package io.github.d1nooo.tts.service;

import io.github.d1nooo.tts.dto.AzureVoiceInfo;
import io.github.d1nooo.tts.dto.VoiceDto;
import io.github.d1nooo.tts.dto.VoiceListResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AzureSpeechServiceTest {

    private static final String DEFAULT_VOICE = "FunAudioLLM/CosyVoice2-0.5B:alex";
    private static final String DEFAULT_MODEL = "FunAudioLLM/CosyVoice2-0.5B";

    private TtsService ttsService;
    private AzureSpeechService service;

    @BeforeEach
    void setUp() {
        ttsService = mock(TtsService.class);
        service = new AzureSpeechService(ttsService, DEFAULT_VOICE, DEFAULT_MODEL);
    }

    @Test
    void parsesSimpleSsml() {
        String ssml = "<speak version='1.0' xml:lang='zh-CN'>"
                + "<voice name='alex'>你好，世界</voice></speak>";

        AzureSpeechService.SynthesisInput input = service.parseSsml(ssml);

        assertEquals("alex", input.voiceName());
        assertEquals("你好，世界", input.text());
        assertEquals(1.0, input.speed());
    }

    @Test
    void parsesProsodyRatePercentage() {
        String ssml = "<speak version='1.0' xml:lang='zh-CN'><voice name='alex'>"
                + "<prosody rate='+25.00%'>hello</prosody></voice></speak>";

        AzureSpeechService.SynthesisInput input = service.parseSsml(ssml);

        assertEquals(1.25, input.speed(), 1e-9);
        assertEquals("hello", input.text());
    }

    @Test
    void parsesNamespacedSsml() {
        String ssml = "<speak version='1.0' xmlns='http://www.w3.org/2001/10/synthesis' xml:lang='en-US'>"
                + "<voice name='anna'>Hello world</voice></speak>";

        AzureSpeechService.SynthesisInput input = service.parseSsml(ssml);

        assertEquals("anna", input.voiceName());
        assertEquals("Hello world", input.text());
    }

    @Test
    void rejectsDoctypeToPreventXxe() {
        String ssml = "<?xml version='1.0'?><!DOCTYPE speak [<!ENTITY xxe SYSTEM 'file:///etc/passwd'>]>"
                + "<speak><voice name='alex'>&xxe;</voice></speak>";

        assertThrows(IllegalArgumentException.class, () -> service.parseSsml(ssml));
    }

    @Test
    void rejectsPlainTextBody() {
        assertThrows(IllegalArgumentException.class, () -> service.parseSsml("just some text"));
    }

    @Test
    void rejectsSsmlWithoutVoiceElement() {
        assertThrows(IllegalArgumentException.class,
                () -> service.parseSsml("<speak version='1.0'>no voice here</speak>"));
    }

    @Test
    void parsesNamedRates() {
        assertEquals(0.5, service.parseRate("x-slow"));
        assertEquals(1.0, service.parseRate("medium"));
        assertEquals(2.0, service.parseRate("x-fast"));
    }

    @Test
    void parsesBareMultiplierRate() {
        assertEquals(1.5, service.parseRate("1.5"), 1e-9);
    }

    @Test
    void clampsExtremeRates() {
        assertEquals(0.25, service.parseRate("-90%"), 1e-9);
        assertEquals(4.0, service.parseRate("+900%"), 1e-9);
    }

    @Test
    void rejectsInvalidRate() {
        assertThrows(IllegalArgumentException.class, () -> service.parseRate("very-fast-indeed"));
    }

    @Test
    void mapsMissingOutputFormatToAzureDefault() {
        AzureSpeechService.AudioFormat format = service.resolveOutputFormat(null);

        assertEquals("wav", format.responseFormat());
        assertEquals(24000, format.sampleRate());
    }

    @Test
    void mapsMp3OutputFormat() {
        AzureSpeechService.AudioFormat format = service.resolveOutputFormat("audio-24khz-96kbitrate-mono-mp3");

        assertEquals("mp3", format.responseFormat());
        assertEquals(24000, format.sampleRate());
        assertEquals("audio/mpeg", format.contentType());
    }

    @Test
    void mapsRawPcmOutputFormat() {
        AzureSpeechService.AudioFormat format = service.resolveOutputFormat("raw-16khz-16bit-mono-pcm");

        assertEquals("pcm", format.responseFormat());
        assertEquals(16000, format.sampleRate());
    }

    @Test
    void rejectsUnknownOutputFormat() {
        assertThrows(IllegalArgumentException.class,
                () -> service.resolveOutputFormat("audio-96khz-512kbitrate-stereo-flac"));
    }

    @Test
    void resolvesBuiltinVoiceShortName() {
        assertEquals(DEFAULT_MODEL + ":anna", service.resolveVoice("Anna"));
    }

    @Test
    void passesThroughFullVoiceReferences() {
        assertEquals("speech:my-voice:abc:123", service.resolveVoice("speech:my-voice:abc:123"));
        assertEquals(DEFAULT_MODEL + ":alex", service.resolveVoice(DEFAULT_MODEL + ":alex"));
    }

    @Test
    void resolvesCustomVoiceByName() {
        VoiceDto custom = new VoiceDto(DEFAULT_MODEL, "my-podcast-voice", "sample text", "speech:my-podcast-voice:x:y");
        when(ttsService.getVoiceList()).thenReturn(new VoiceListResponse(List.of(custom)));

        assertEquals("speech:my-podcast-voice:x:y", service.resolveVoice("my-podcast-voice"));
    }

    @Test
    void fallsBackToDefaultVoiceForUnknownNames() {
        when(ttsService.getVoiceList()).thenReturn(new VoiceListResponse(List.of()));

        assertEquals(DEFAULT_VOICE, service.resolveVoice("zh-CN-XiaoxiaoNeural"));
    }

    @Test
    void blankVoiceNameUsesDefaultVoice() {
        assertEquals(DEFAULT_VOICE, service.resolveVoice("  "));
    }

    @Test
    void listVoicesIncludesBuiltinAndCustomVoices() {
        VoiceDto custom = new VoiceDto(DEFAULT_MODEL, "my-voice", "sample", "speech:my-voice:x:y");
        when(ttsService.getVoiceList()).thenReturn(new VoiceListResponse(List.of(custom)));

        List<AzureVoiceInfo> voices = service.listVoices();

        assertTrue(voices.size() >= 9, "expected 8 built-in voices plus 1 custom voice");
        assertTrue(voices.stream().anyMatch(v -> "alex".equals(v.getShortName())));
        assertTrue(voices.stream().anyMatch(v -> "my-voice".equals(v.getShortName())
                && "CustomNeural".equals(v.getVoiceType())));
    }

    @Test
    void listVoicesSurvivesUpstreamFailure() {
        when(ttsService.getVoiceList()).thenThrow(new RuntimeException("upstream down"));

        List<AzureVoiceInfo> voices = service.listVoices();

        assertEquals(8, voices.size());
    }
}
