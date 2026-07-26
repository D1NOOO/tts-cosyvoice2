package io.github.d1nooo.tts.exception;

/**
 * Exception thrown when TTS API calls fail
 */
public class TtsApiException extends TtsException {
    
    private final int statusCode;
    private final String responseBody;
    
    public TtsApiException(String message, int statusCode, String responseBody) {
        super(message);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }
    
    public TtsApiException(String message, int statusCode, String responseBody, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }
    
    public int getStatusCode() {
        return statusCode;
    }
    
    public String getResponseBody() {
        return responseBody;
    }
}
