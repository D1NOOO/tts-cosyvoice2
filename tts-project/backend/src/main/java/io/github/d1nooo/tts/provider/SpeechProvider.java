package io.github.d1nooo.tts.provider;

import io.github.d1nooo.tts.dto.TtsRequest;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;

/** Transport boundary for a resolved synthesis request, independent of the public API. */
public interface SpeechProvider {

    /** The caller owns the returned response and must close it, even after a partial read. */
    Audio open(TtsRequest request) throws IOException;

    interface Audio extends Closeable {
        InputStream input();
    }
}
