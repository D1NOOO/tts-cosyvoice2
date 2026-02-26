package com.example.tts.controller;

import com.example.tts.dto.DeleteVoiceRequest;
import com.example.tts.dto.TtsGetRequest;
import com.example.tts.dto.TtsRequest;
import com.example.tts.dto.VoiceListResponse;
import com.example.tts.service.TtsService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/tts")
@CrossOrigin(origins = "*")
public class TtsController {

    private static final Logger logger = LoggerFactory.getLogger(TtsController.class);

    private final TtsService ttsService;

    public TtsController(TtsService ttsService) {
        this.ttsService = ttsService;
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("OK");
    }

    /**
     * Upload user voice reference
     */
    @PostMapping("/voice/upload")
    public ResponseEntity<String> uploadVoice(
            @RequestParam("file") MultipartFile file,
            @RequestParam("model") String model,
            @RequestParam("customName") String customName,
            @RequestParam("text") String text) {
        logger.info("收到音色上传请求 - 文件名: {}, 模型: {}, 音色名称: {}, 文本: {}",
                file.getOriginalFilename(), model, customName, text);

        String result = ttsService.uploadVoice(file, model, customName, text);
        logger.info("音色上传成功: {}", result);
        return ResponseEntity.ok(result);
    }

    /**
     * Get user voice list
     */
    @GetMapping("/voice/list")
    public ResponseEntity<VoiceListResponse> getVoiceList(HttpServletRequest request) throws IOException {
        String clientIp = getClientIp(request);
        String userAgent = request.getHeader("User-Agent");
        logger.info("收到获取音色列表请求 - 客户端IP: {}, User-Agent: {}", clientIp, userAgent);
        VoiceListResponse response = ttsService.getVoiceList();

        if (response.getResult() != null && !response.getResult().isEmpty()) {
            logger.info("获取音色列表成功，共 {} 个音色:", response.getResult().size());
            for (int i = 0; i < response.getResult().size(); i++) {
                var voice = response.getResult().get(i);
                logger.info("  [{}] 音色名称: {}, 模型: {}, URI: {}, 文本: {}",
                        i + 1,
                        voice.getCustomName(),
                        voice.getModel(),
                        voice.getUri(),
                        voice.getText());
            }
        } else {
            logger.info("获取音色列表成功，当前没有音色");
        }

        return ResponseEntity.ok(response);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * Delete user voice
     */
    @PostMapping("/voice/delete")
    public ResponseEntity<String> deleteVoice(@RequestBody DeleteVoiceRequest request) {
        logger.info("收到删除音色请求 - URI: {}", request.getUri());
        String result = ttsService.deleteVoice(request.getUri());
        logger.info("删除音色成功: {}", result);
        return ResponseEntity.ok(result);
    }

    /**
     * Generate speech from text
     */
    @PostMapping("/speech")
    public ResponseEntity<byte[]> generateSpeech(@RequestBody TtsRequest request) {
        logger.info("收到语音生成请求 - 输入文本: {}, 音色: {}, 格式: {}, 采样率: {}, 语速: {}, 音量: {}",
                request.getInput(),
                request.getVoice(),
                request.getResponseFormat(),
                request.getSampleRate(),
                request.getSpeed(),
                request.getGain());
        try {
            byte[] audioData = ttsService.generateSpeech(request);
            logger.info("语音生成成功，音频大小: {} bytes", audioData.length);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(getMediaTypeForFormat(request.getResponseFormat()));
            headers.setContentDispositionFormData("attachment", "speech." + request.getResponseFormat());

            return new ResponseEntity<>(audioData, headers, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("语音生成失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * Generate speech from text (GET request)
     * 前端使用 text 和 uri 参数，后端转换为 input 和 voice 调用第三方API
     */
    @GetMapping("/speech")
    public ResponseEntity<byte[]> generateSpeechGet(
            @RequestParam(value = "model", defaultValue = "FunAudioLLM/CosyVoice2-0.5B") String model,
            @RequestParam("text") String text,
            @RequestParam("uri") String uri,
            @RequestParam(value = "responseFormat", defaultValue = "mp3") String responseFormat,
            @RequestParam(value = "sampleRate", defaultValue = "44100") Integer sampleRate,
            @RequestParam(value = "stream", defaultValue = "true") Boolean stream,
            @RequestParam(value = "speed", defaultValue = "1.0") Double speed,
            @RequestParam(value = "gain", defaultValue = "0.0") Double gain) {
        logger.info("收到语音生成请求 (GET) - 文本: {}, 音色: {}", text, uri);

        try {
            // 将前端参数 text/uri 映射为后端 input/voice
            TtsGetRequest request = new TtsGetRequest(model, text, uri);
            request.setResponseFormat(responseFormat);
            request.setSampleRate(sampleRate);
            request.setStream(stream);
            request.setSpeed(speed);
            request.setGain(gain);

            byte[] audioData = ttsService.generateSpeechGet(request);
            logger.info("语音生成成功，音频大小: {} bytes", audioData.length);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(getMediaTypeForFormat(responseFormat));
            headers.setContentDispositionFormData("attachment", "speech." + responseFormat);

            return new ResponseEntity<>(audioData, headers, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("语音生成失败 - 文本: {}, 音色: {}, 错误: {}", text, uri, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    private MediaType getMediaTypeForFormat(String format) {
        switch (format.toLowerCase()) {
            case "mp3":
                return MediaType.valueOf("audio/mpeg");
            case "wav":
                return MediaType.valueOf("audio/wav");
            case "opus":
                return MediaType.valueOf("audio/opus");
            case "pcm":
                return MediaType.valueOf("audio/pcm");
            default:
                return MediaType.valueOf("audio/mpeg");
        }
    }
}