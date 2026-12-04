package io.github.d1nooo.tts.exception;

import io.github.d1nooo.tts.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for standardized error responses (OpenAI API compatible)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(TtsApiException.class)
    public ResponseEntity<ErrorResponse> handleTtsApiException(TtsApiException ex) {
        logger.error("TTS API错误: {}, 状态码: {}", ex.getMessage(), ex.getStatusCode(), ex);

        String errorType = mapHttpStatusToErrorType(ex.getStatusCode());
        String errorCode = mapStatusCodeToErrorCode(ex.getStatusCode());

        ErrorResponse errorResponse = new ErrorResponse(
                ex.getMessage(),
                errorType,
                errorCode
        );

        HttpStatus status = ex.getStatusCode() >= 500
            ? HttpStatus.BAD_GATEWAY
            : HttpStatus.BAD_REQUEST;

        return ResponseEntity.status(status).body(errorResponse);
    }

    @ExceptionHandler(TtsException.class)
    public ResponseEntity<ErrorResponse> handleTtsException(TtsException ex) {
        logger.error("TTS服务错误: {}", ex.getMessage(), ex);

        ErrorResponse errorResponse = new ErrorResponse(
                ex.getMessage(),
                "server_error",
                "internal_error"
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex) {
        logger.error("文件上传大小超限: {}", ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                "上传文件大小不能超过10MB",
                "invalid_request_error",
                "file_too_large"
        );

        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(errorResponse);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        logger.error("参数错误: {}", ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                ex.getMessage(),
                "invalid_request_error",
                "invalid_parameter"
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ErrorResponse> handleSecurityException(SecurityException ex) {
        logger.error("Authentication failed: {}", ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                ex.getMessage(),
                "authentication_error",
                "unauthorized"
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        logger.error("参数验证失败: {}", ex.getMessage());

        String paramName = ex.getBindingResult().getFieldError() != null
                ? ex.getBindingResult().getFieldError().getField()
                : "unknown";
        String errorMessage = ex.getBindingResult().getFieldError() != null
                ? ex.getBindingResult().getFieldError().getDefaultMessage()
                : "参数验证失败";

        ErrorResponse errorResponse = new ErrorResponse(
                errorMessage,
                "invalid_request_error",
                "invalid_parameter",
                paramName
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErrorResponse> handleBindException(BindException ex) {
        logger.error("参数绑定失败: {}", ex.getMessage());

        String paramName = ex.getBindingResult().getFieldError() != null
                ? ex.getBindingResult().getFieldError().getField()
                : "unknown";
        String errorMessage = ex.getBindingResult().getFieldError() != null
                ? ex.getBindingResult().getFieldError().getDefaultMessage()
                : "参数绑定失败";

        ErrorResponse errorResponse = new ErrorResponse(
                errorMessage,
                "invalid_request_error",
                "invalid_parameter",
                paramName
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(StreamingUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleStreamingUnavailable(StreamingUnavailableException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorResponse(ex.getMessage(), "server_error", "service_unavailable"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, HttpServletResponse response) throws Exception {
        if (response.isCommitted()) {
            // Once audio has started there is no valid way to append an API error body.
            throw ex;
        }
        logger.error("未预期的错误: {}", ex.getMessage(), ex);

        ErrorResponse errorResponse = new ErrorResponse(
                "处理请求时发生错误，请稍后重试",
                "server_error",
                "internal_error"
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    /**
     * Map HTTP status code to error type (OpenAI API compatible)
     */
    private String mapHttpStatusToErrorType(int statusCode) {
        if (statusCode >= 400 && statusCode < 500) {
            return "invalid_request_error";
        } else if (statusCode >= 500) {
            return "server_error";
        } else if (statusCode == 401) {
            return "authentication_error";
        } else if (statusCode == 403) {
            return "permission_error";
        } else if (statusCode == 429) {
            return "rate_limit_error";
        }
        return "api_error";
    }

    /**
     * Map status code to error code
     */
    private String mapStatusCodeToErrorCode(int statusCode) {
        switch (statusCode) {
            case 400:
                return "invalid_parameter";
            case 401:
                return "unauthorized";
            case 403:
                return "forbidden";
            case 404:
                return "not_found";
            case 429:
                return "rate_limit_exceeded";
            case 500:
                return "internal_error";
            case 502:
            case 503:
                return "service_unavailable";
            default:
                return "api_error";
        }
    }
}
