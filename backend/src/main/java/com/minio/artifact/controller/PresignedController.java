package com.minio.artifact.controller;

import com.minio.artifact.model.Arquivo;
import com.minio.artifact.repository.ArquivoRepository;
import com.minio.artifact.service.PresignedService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/presigned")
@CrossOrigin("*")
@RequiredArgsConstructor
public class PresignedController {

    private final PresignedService presignedService;
    private final ArquivoRepository arquivoRepository;

    @GetMapping("/url")
    public String gerarUrl(@RequestParam("nomeArquivo") String nomeArquivo) {
        return presignedService.gerarPresignedUrl(nomeArquivo);
    }

    @PostMapping("/confirmar")
    public Arquivo confirmar(@RequestBody Arquivo arquivo) {
        return arquivoRepository.save(arquivo);
    }
}