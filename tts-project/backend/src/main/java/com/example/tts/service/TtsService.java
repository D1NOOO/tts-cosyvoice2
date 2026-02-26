package com.example.tts.service;

import com.example.tts.dto.DeleteVoiceRequest;
import com.example.tts.dto.TtsGetRequest;
import com.example.tts.dto.TtsRequest;
import com.example.tts.dto.VoiceListResponse;
import com.example.tts.exception.TtsApiException;
import com.example.tts.exception.TtsException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class TtsService {

    private static final Logger logger = LoggerFactory.getLogger(TtsService.class);

    @Value("${tts.api.base-url}")
    private String baseUrl;

    @Value("${tts.api.auth-token}")
    private String authToken;

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    public TtsService(OkHttpClient httpClient, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    /**
     * Upload user voice reference
     */
    public String uploadVoice(org.springframework.web.multipart.MultipartFile file, String model, String customName,
            String text) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        String url = baseUrl + "/uploads/audio/voice";

        MultipartBody.Builder bodyBuilder = new MultipartBody.Builder()
                .setType(MultipartBody.FORM);

        try {
            byte[] fileBytes = file.getBytes();
            bodyBuilder.addFormDataPart("file", file.getOriginalFilename(),
                    RequestBody.create(fileBytes, MediaType.parse("audio/*"), 0, fileBytes.length));
        } catch (IOException e) {
            logger.error("读取上传文件失败: {}", file.getOriginalFilename(), e);
            throw new TtsException("读取上传文件失败: " + e.getMessage(), e);
        }

        bodyBuilder.addFormDataPart("model", model);
        bodyBuilder.addFormDataPart("customName", customName);
        bodyBuilder.addFormDataPart("text", text);

        Request request = new Request.Builder()
                .url(url)
                .post(bodyBuilder.build())
                .addHeader("Authorization", "Bearer " + authToken)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";

            if (!response.isSuccessful()) {
                logger.error("上传音色失败 - 状态码: {}, 响应: {}", response.code(), responseBody);
                throw new TtsApiException(
                        "上传音色失败: " + response.message(),
                        response.code(),
                        responseBody);
            }

            logger.info("上传音色成功 - 文件名: {}, 音色名称: {}, 响应: {}",
                    file.getOriginalFilename(), customName, responseBody);
            return responseBody;
        } catch (IOException e) {
            logger.error("上传音色请求失败 - 文件名: {}, 音色名称: {}",
                    file.getOriginalFilename(), customName, e);
            throw new TtsException("上传音色请求失败: " + e.getMessage(), e);
        }
    }

    /**
     * Get user voice list
     */
    public VoiceListResponse getVoiceList() {
        String url = baseUrl + "/audio/voice/list";

        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("Authorization", "Bearer " + authToken)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";

            if (!response.isSuccessful()) {
                logger.error("获取音色列表失败 - 状态码: {}, 响应: {}", response.code(), responseBody);
                throw new TtsApiException(
                        "获取音色列表失败: " + response.message(),
                        response.code(),
                        responseBody);
            }

            VoiceListResponse result = objectMapper.readValue(responseBody, VoiceListResponse.class);
            logger.info("获取音色列表成功 - 音色数量: {}",
                    result.getResult() != null ? result.getResult().size() : 0);
            return result;
        } catch (IOException e) {
            logger.error("获取音色列表请求失败", e);
            throw new TtsException("获取音色列表请求失败: " + e.getMessage(), e);
        }
    }

    /**
     * Delete user voice
     */
    public String deleteVoice(String uri) {
        if (uri == null || uri.trim().isEmpty()) {
            throw new IllegalArgumentException("音色URI不能为空");
        }

        String url = baseUrl + "/audio/voice/deletions";

        DeleteVoiceRequest deleteRequest = new DeleteVoiceRequest(uri);
        String jsonBody;
        try {
            jsonBody = objectMapper.writeValueAsString(deleteRequest);
        } catch (JsonProcessingException e) {
            logger.error("序列化删除请求失败", e);
            throw new TtsException("序列化删除请求失败: " + e.getMessage(), e);
        }

        RequestBody requestBody = RequestBody.create(jsonBody, MediaType.parse("application/json"));

        Request request = new Request.Builder()
                .url(url)
                .post(requestBody)
                .addHeader("Authorization", "Bearer " + authToken)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";

            if (!response.isSuccessful()) {
                logger.error("删除音色失败 - URI: {}, 状态码: {}, 响应: {}",
                        uri, response.code(), responseBody);
                throw new TtsApiException(
                        "删除音色失败: " + response.message(),
                        response.code(),
                        responseBody);
            }

            logger.info("删除音色成功 - URI: {}, 响应: {}", uri, responseBody);
            return responseBody;
        } catch (IOException e) {
            logger.error("删除音色请求失败 - URI: {}", uri, e);
            throw new TtsException("删除音色请求失败: " + e.getMessage(), e);
        }
    }

    /**
     * Generate speech from text
     */
    public byte[] generateSpeech(TtsRequest ttsRequest) {
        if (ttsRequest.getInput() == null || ttsRequest.getInput().trim().isEmpty()) {
            throw new IllegalArgumentException("输入文本不能为空");
        }

        String url = baseUrl + "/audio/speech";

        String jsonBody;
        try {
            jsonBody = objectMapper.writeValueAsString(ttsRequest);
        } catch (JsonProcessingException e) {
            logger.error("序列化TTS请求失败", e);
            throw new TtsException("序列化TTS请求失败: " + e.getMessage(), e);
        }

        RequestBody requestBody = RequestBody.create(jsonBody, MediaType.parse("application/json"));

        Request request = new Request.Builder()
                .url(url)
                .post(requestBody)
                .addHeader("Authorization", "Bearer " + authToken)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String responseBody = response.body() != null ? response.body().string() : "";
                logger.error("生成语音失败 - 输入文本: {}, 状态码: {}, 响应: {}",
                        ttsRequest.getInput(), response.code(), responseBody);
                throw new TtsApiException(
                        "生成语音失败: " + response.message(),
                        response.code(),
                        responseBody);
            }

            byte[] result = response.body() != null ? response.body().bytes() : new byte[0];
            logger.info("生成语音成功 - 输入文本: {}, 音频大小: {} bytes",
                    ttsRequest.getInput(), result.length);
            return result;
        } catch (IOException e) {
            logger.error("生成语音请求失败 - 输入文本: {}", ttsRequest.getInput(), e);
            throw new TtsException("生成语音请求失败: " + e.getMessage(), e);
        }
    }

    /**
     * Generate speech from text (GET request)
     * Controller接收GET请求，但调用第三方API时使用POST
     */
    public byte[] generateSpeechGet(TtsGetRequest request) {
        if (request.getInput() == null || request.getInput().trim().isEmpty()) {
            throw new IllegalArgumentException("输入文本不能为空");
        }

        String url = baseUrl + "/audio/speech";

        // 使用POST方式调用第三方API（而不是GET）
        String jsonBody;
        try {
            jsonBody = objectMapper.writeValueAsString(request);
        } catch (JsonProcessingException e) {
            logger.error("序列化TTS请求失败", e);
            throw new TtsException("序列化TTS请求失败: " + e.getMessage(), e);
        }

        RequestBody requestBody = RequestBody.create(jsonBody, MediaType.parse("application/json"));

        Request httpRequest = new Request.Builder()
                .url(url)
                .post(requestBody) // 使用POST而不是GET
                .addHeader("Authorization", "Bearer " + authToken)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = httpClient.newCall(httpRequest).execute()) {
            if (!response.isSuccessful()) {
                String responseBody = response.body() != null ? response.body().string() : "";
                logger.error("第三方TTS API调用失败 - 状态码: {}, 响应: {}, 文本: {}, 音色: {}",
                        response.code(), responseBody, request.getInput(), request.getVoice());
                throw new TtsApiException(
                        "生成语音失败: " + response.message(),
                        response.code(),
                        responseBody);
            }

            byte[] result = response.body() != null ? response.body().bytes() : new byte[0];
            return result;
        } catch (IOException e) {
            logger.error("TTS API请求失败 - 文本: {}, 音色: {}",
                    request.getInput(), request.getVoice(), e);
            throw new TtsException("生成语音请求失败: " + e.getMessage(), e);
        }
    }
}
