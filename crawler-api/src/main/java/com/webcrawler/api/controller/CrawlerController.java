package com.webcrawler.api.controller;

import com.webcrawler.api.dto.PriceSyncRequestDTO;
import com.webcrawler.api.dto.ProductResponseDTO;
import com.webcrawler.api.service.CrawlerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/crawler")
@RequiredArgsConstructor
public class CrawlerController {

    private final CrawlerService crawlerService;

    // Crawler chama essa rota (GET) para pegar a fila de hoje
    @GetMapping("/urls")
    public ResponseEntity<List<ProductResponseDTO.ProductUrlResponseDTO>> getPendingUrls() {
        return ResponseEntity.ok(crawlerService.getUrlsToCrawl());
    }

    // Crawler chama essa rota (POST) para devolver o preço extraído
    @PostMapping("/sync")
    public ResponseEntity<Void> syncPrice(@RequestBody @Valid PriceSyncRequestDTO request) {
        crawlerService.syncPrice(request);
        return ResponseEntity.ok().build();
    }
}
