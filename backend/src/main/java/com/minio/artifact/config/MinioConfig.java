package com.minio.artifact.config;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MinioConfig {
    @Value("${minio.endpoint}")
    private String minioEndpoint;

    @Bean
    public MinioClient minioClient(){

        return MinioClient.builder()
                .endpoint(minioEndpoint)
                .credentials(
                        "admin",
                        "admin123"
                )
                .build();
    }
}
