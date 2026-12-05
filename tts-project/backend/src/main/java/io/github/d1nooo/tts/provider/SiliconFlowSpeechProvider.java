package io.github.d1nooo.tts.provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.d1nooo.tts.dto.TtsRequest;
import io.github.d1nooo.tts.exception.TtsApiException;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class SiliconFlowSpeechProvider implements SpeechProvider {
    private final OkHttpClient client;
    private final ObjectMapper mapper;
    private final String baseUrl;
    private final String token;

    public SiliconFlowSpeechProvider(OkHttpClient client, ObjectMapper mapper,
                                    @Value("${tts.api.base-url}") String baseUrl,
                                    @Value("${tts.api.auth-token}") String token) {
        this.client = client;
        this.mapper = mapper;
        this.baseUrl = baseUrl;
        this.token = token;
    }

    @Override
    public Audio open(TtsRequest request) throws IOException {
        Request upstream = new Request.Builder()
                .url(baseUrl + "/audio/speech")
                .header("Authorization", "Bearer " + token)
                .post(RequestBody.create(mapper.writeValueAsString(request), MediaType.get("application/json")))
                .build();
        Response response = client.newCall(upstream).execute();
        if (!response.isSuccessful()) {
            int status = response.code();
            response.close();
            // Upstream errors may echo the input; never include the body in a log or client response.
            throw new TtsApiException("生成语音失败：上游返回 HTTP " + status, status, "");
        }
        ResponseBody body = response.body();
        MediaType type = body == null ? null : body.contentType();
        if (body == null || (type != null && ("text".equals(type.type())
                || "json".equals(type.subtype()) || type.subtype().endsWith("+json")))) {
            if (body != null) {
                response.close();
            }
            throw new TtsApiException("语音供应商没有返回音频", 502, "");
        }
        return new Audio() {
            @Override
            public InputStream input() {
                return body.byteStream();
            }

            @Override
            public void close() {
                response.close();
            }
        };
    }
}
