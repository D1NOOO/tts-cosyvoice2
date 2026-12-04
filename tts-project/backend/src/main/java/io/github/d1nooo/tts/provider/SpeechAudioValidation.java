package io.github.d1nooo.tts.provider;

import io.github.d1nooo.tts.dto.TtsRequest;
import io.github.d1nooo.tts.exception.TtsApiException;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class SpeechAudioValidation {
    private static final int PREFIX_LIMIT = 64 * 1024;
    private static final int[] MPEG1_LAYER3 = {0, 32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320};
    private static final int[] MPEG2_LAYER3 = {0, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160};
    private static final int[] MPEG1_RATES = {44100, 48000, 32000};

    private SpeechAudioValidation() {}

    static InputStream validateAzurePrefix(InputStream raw, TtsRequest request) throws IOException {
        BufferedInputStream in = new BufferedInputStream(raw);
        in.mark(PREFIX_LIMIT);
        if ("wav".equalsIgnoreCase(request.getResponseFormat())) {
            validateWavPrefix(in.readNBytes(12));
        } else {
            validateMp3FirstFrame(in, request.getSampleRate());
        }
        in.reset();
        return in;
    }

    public static void validateBuffered(byte[] data, TtsRequest request, boolean azure) {
        if (data.length == 0) {
            throw invalidAudio();
        }
        if ("wav".equalsIgnoreCase(request.getResponseFormat())) {
            validateWavPrefix(data);
            if (azure) {
                validatePcmWav(data, request.getSampleRate());
            }
        }
    }

    private static void validateWavPrefix(byte[] b) {
        if (b.length < 12 || !at(b, 0, "RIFF") || !at(b, 8, "WAVE")) {
            throw invalidAudio();
        }
    }

    private static void validatePcmWav(byte[] b, int sampleRate) {
        if (le(b, 4, 4) + 8 != b.length) {
            throw invalidAudio();
        }
        boolean format = false;
        boolean data = false;
        for (int pos = 12; pos <= b.length - 8; ) {
            long size = le(b, pos + 4, 4);
            long next = pos + 8L + size + (size & 1);
            if (next > b.length) {
                throw invalidAudio();
            }
            if (at(b, pos, "fmt ")) {
                if (size < 16 || le(b, pos + 8, 2) != 1 || le(b, pos + 10, 2) != 1
                        || le(b, pos + 12, 4) != sampleRate || le(b, pos + 22, 2) != 16) {
                    throw invalidAudio();
                }
                format = true;
            } else if (at(b, pos, "data") && size > 0 && (size & 1) == 0) {
                data = true;
            }
            pos = (int) next;
        }
        if (!format || !data) {
            throw invalidAudio();
        }
    }

    private static void validateMp3FirstFrame(InputStream in, int sampleRate) throws IOException {
        byte[] h = in.readNBytes(4);
        int skipped = 0;
        if (h.length == 4 && at(h, 0, "ID3")) {
            byte[] rest = in.readNBytes(6);
            if (rest.length != 6) {
                throw invalidAudio();
            }
            int size = 0;
            for (int i = 2; i < 6; i++) {
                if ((rest[i] & 0x80) != 0) {
                    throw invalidAudio();
                }
                size = (size << 7) | rest[i];
            }
            int tag = size + ((h[3] == 4 && (rest[1] & 0x10) != 0) ? 10 : 0);
            skipped = tag + 10;
            if (skipped > PREFIX_LIMIT - 4096 || in.readNBytes(tag).length != tag) {
                throw invalidAudio();
            }
            h = in.readNBytes(4);
        }
        if (h.length != 4 || (h[0] & 0xff) != 0xff || (h[1] & 0xe0) != 0xe0 || (h[1] & 6) != 2) {
            throw invalidAudio();
        }
        int version = (h[1] >> 3) & 3;
        int rateIndex = (h[2] >> 2) & 3;
        int bitrateIndex = (h[2] >> 4) & 15;
        if (version == 1 || rateIndex == 3 || bitrateIndex == 0 || bitrateIndex == 15) {
            throw invalidAudio();
        }
        int rate = MPEG1_RATES[rateIndex] / (version == 3 ? 1 : version == 2 ? 2 : 4);
        int bitrate = (version == 3 ? MPEG1_LAYER3 : MPEG2_LAYER3)[bitrateIndex];
        int length = (version == 3 ? 144000 : 72000) * bitrate / rate + ((h[2] >> 1) & 1);
        if (rate != sampleRate || (h[3] & 0xc0) != 0xc0 || skipped + length >= PREFIX_LIMIT
                || in.readNBytes(length - 4).length != length - 4) {
            throw invalidAudio();
        }
    }

    private static boolean at(byte[] bytes, int offset, String magic) {
        byte[] expected = magic.getBytes(StandardCharsets.US_ASCII);
        if (bytes.length - offset < expected.length) {
            return false;
        }
        for (int i = 0; i < expected.length; i++) {
            if (bytes[offset + i] != expected[i]) {
                return false;
            }
        }
        return true;
    }

    private static long le(byte[] b, int offset, int width) {
        long result = 0;
        for (int i = 0; i < width; i++) {
            result |= (long) (b[offset + i] & 0xff) << (8 * i);
        }
        return result;
    }

    private static TtsApiException invalidAudio() {
        return new TtsApiException("语音供应商返回空音频或不符合请求的音频格式", 502, "");
    }
}
