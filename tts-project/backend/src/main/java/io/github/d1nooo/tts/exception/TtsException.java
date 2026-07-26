package io.github.d1nooo.tts.exception;

/**
 * Base exception for TTS service errors
 */
public class TtsException extends RuntimeException {
    
    public TtsException(String message) {
        super(message);
    }
    
    public TtsException(String message, Throwable cause) {
        super(message, cause);
    }
}
