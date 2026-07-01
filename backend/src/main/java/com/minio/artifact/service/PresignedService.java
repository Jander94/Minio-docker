package com.minio.artifact.service;

import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class PresignedService {
    private final MinioClient minioClient;

    @Value("${minio.bucket}")
    private String bucket;

    @Value("${minio.endpoint}")
    private String minioEndpoint;

    public String gerarPresignedUrl(String nomeOriginal) {
        try{
            String nomeArquivo = UUID.randomUUID() + "-" + nomeOriginal;

            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.PUT)
                            .object(nomeArquivo)
                            .bucket(bucket)
                            .expiry(5, TimeUnit.MINUTES)
                            .build()
            );

        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar presigned URL", e);
        }
    }
}
