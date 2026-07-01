package com.minio.artifact.controller;

import com.minio.artifact.model.Arquivo;
import com.minio.artifact.repository.ArquivoRepository;
import com.minio.artifact.service.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/upload")
@CrossOrigin("*")
@RequiredArgsConstructor
public class UploadController {

    private final StorageService storageService;
    private final ArquivoRepository arquivoRepository;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String upload(
            @RequestParam("arquivo")MultipartFile arquivo,
            @RequestParam("nome") String nome

            ) {
        return storageService.upload(arquivo, nome);
    }

    @GetMapping
    public List<Arquivo> all() {
        return arquivoRepository.findAll();
    }
}
