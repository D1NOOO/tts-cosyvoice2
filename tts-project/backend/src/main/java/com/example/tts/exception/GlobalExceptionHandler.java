package com.example.tts.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for standardized error responses
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    @ExceptionHandler(TtsApiException.class)
    public ResponseEntity<Map<String, Object>> handleTtsApiException(TtsApiException ex) {
        logger.error("TTS API错误: {}, 状态码: {}", ex.getMessage(), ex.getStatusCode(), ex);
        
        Map<String, Object> error = new HashMap<>();
        error.put("error", "TTS API调用失败");
        error.put("message", ex.getMessage());
        error.put("statusCode", ex.getStatusCode());
        
        HttpStatus status = ex.getStatusCode() >= 500 
            ? HttpStatus.BAD_GATEWAY 
            : HttpStatus.BAD_REQUEST;
        
        return ResponseEntity.status(status).body(error);
    }
    
    @ExceptionHandler(TtsException.class)
    public ResponseEntity<Map<String, Object>> handleTtsException(TtsException ex) {
        logger.error("TTS服务错误: {}", ex.getMessage(), ex);
        
        Map<String, Object> error = new HashMap<>();
        error.put("error", "TTS服务错误");
        error.put("message", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
    
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException ex) {
        logger.error("文件上传大小超限: {}", ex.getMessage());
        
        Map<String, Object> error = new HashMap<>();
        error.put("error", "文件大小超限");
        error.put("message", "上传文件大小不能超过10MB");
        
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(error);
    }
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        logger.error("参数错误: {}", ex.getMessage());
        
        Map<String, Object> error = new HashMap<>();
        error.put("error", "参数错误");
        error.put("message", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        logger.error("未预期的错误: {}", ex.getMessage(), ex);
        
        Map<String, Object> error = new HashMap<>();
        error.put("error", "服务器内部错误");
        error.put("message", "处理请求时发生错误，请稍后重试");
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
