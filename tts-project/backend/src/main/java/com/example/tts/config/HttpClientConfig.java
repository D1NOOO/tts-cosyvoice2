package com.example.tts.config;

import okhttp3.ConnectionPool;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * HTTP client configuration with connection pooling and logging
 */
@Configuration
public class HttpClientConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(HttpClientConfig.class);
    
    @Value("${tts.http-client.connect-timeout:30}")
    private int connectTimeout;
    
    @Value("${tts.http-client.read-timeout:60}")
    private int readTimeout;
    
    @Value("${tts.http-client.write-timeout:30}")
    private int writeTimeout;
    
    @Value("${tts.http-client.max-idle-connections:10}")
    private int maxIdleConnections;
    
    @Value("${tts.http-client.keep-alive-duration:300}")
    private int keepAliveDuration;
    
    @Bean
    public OkHttpClient okHttpClient() {
        // Logging interceptor for debugging
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor(logger::debug);
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BASIC);
        
        // Connection pool for reusing connections
        ConnectionPool connectionPool = new ConnectionPool(
            maxIdleConnections,
            keepAliveDuration,
            TimeUnit.SECONDS
        );
        
        OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(connectTimeout, TimeUnit.SECONDS)
            .readTimeout(readTimeout, TimeUnit.SECONDS)
            .writeTimeout(writeTimeout, TimeUnit.SECONDS)
            .connectionPool(connectionPool)
            .addInterceptor(loggingInterceptor)
            .retryOnConnectionFailure(true)
            .build();
        
        logger.info("OkHttpClient配置完成 - 连接超时: {}s, 读取超时: {}s, 写入超时: {}s, 最大空闲连接: {}, 保持连接时间: {}s",
            connectTimeout, readTimeout, writeTimeout, maxIdleConnections, keepAliveDuration);
        
        return client;
    }
}
