package com.minio.artifact.service;

import com.minio.artifact.model.Arquivo;
import com.minio.artifact.repository.ArquivoRepository;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StorageService {
    private final MinioClient minioClient;
    private final ArquivoRepository arquivoRepository;

    @Value("${minio.bucket}")
    private String bucket;
    @Value("${minio.endpoint}")
    private String minioEndpoint;

    public String upload(MultipartFile arquivo, String nome) {
        try {
            String nomeArquivo =
                    UUID.randomUUID() + "-" + arquivo.getOriginalFilename();
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(nomeArquivo)
                            .stream(arquivo.getInputStream(), arquivo.getSize(), -1)
                            .contentType( arquivo.getContentType())
                            .build()
            );
            String url = minioEndpoint + "/" + bucket + "/" + nomeArquivo;

            arquivoRepository.save(Arquivo
                    .builder()
                    .url(url)
                    .nome(nome)
                    .build());
            return url;
        } catch (Exception e) {
            throw new RuntimeException(
                    "Erro ao enviar arquivo para MinIO",
                    e
            );
        }
    }

}
