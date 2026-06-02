package com.webcrawler.api.service;

import com.webcrawler.api.dto.PriceSyncRequestDTO;
import com.webcrawler.api.dto.ProductResponseDTO;
import com.webcrawler.api.exception.ResourceNotFoundException;
import com.webcrawler.api.model.PriceHistory;
import com.webcrawler.api.model.Product;
import com.webcrawler.api.model.ProductUrl;
import com.webcrawler.api.repository.PriceHistoryRepository;
import com.webcrawler.api.repository.ProductUrlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CrawlerService {

    private final ProductUrlRepository productUrlRepository;
    private final PriceHistoryRepository priceHistoryRepository;
    private final JavaMailSender mailSender;

    public List<ProductResponseDTO.ProductUrlResponseDTO> getUrlsToCrawl() {
        // Retorna URLs de produtos que estão ativos
        return productUrlRepository.findByProductActiveTrue().stream()
                .map(u -> ProductResponseDTO.ProductUrlResponseDTO.builder()
                        .id(u.getId())
                        .storeName(u.getStoreName())
                        .url(u.getUrl())
                        .build())
                .collect(Collectors.toList());
    }

    public void syncPrice(PriceSyncRequestDTO request) {
        ProductUrl productUrl = productUrlRepository.findById(request.getProductUrlId())
                .orElseThrow(() -> new ResourceNotFoundException("URL não encontrada id: " + request.getProductUrlId()));

        Product product = productUrl.getProduct();

        PriceHistory history = PriceHistory.builder()
                .productUrl(productUrl)
                .price(request.getPrice())
                .timestamp(LocalDateTime.now())
                .build();
        priceHistoryRepository.save(history);

        log.info("Preço salvo: R$ {} para o produto {}", request.getPrice(), product.getName());

        // Motor de Regras: Verificar se bateu o preço alvo
        if (request.getPrice().compareTo(product.getTargetPrice()) <= 0) {
            sendEmailAlert(product, request.getPrice(), productUrl.getUrl());
        }
    }

    private void sendEmailAlert(Product product, java.math.BigDecimal currentPrice, String link) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo("seu-email-pessoal@gmail.com"); // Configurar destinatário real aqui
            message.setSubject("🚨 ALERTA DE PREÇO: " + product.getName());
            message.setText("O produto " + product.getName() + " atingiu o preço alvo!\n" +
                    "Preço Atual: R$ " + currentPrice + "\n" +
                    "Preço Alvo: R$ " + product.getTargetPrice() + "\n" +
                    "Link da loja: " + link);
            mailSender.send(message);
            log.info("Email de alerta enviado para o produto {}", product.getName());
        } catch (Exception e) {
            log.error("Erro ao enviar email: {}", e.getMessage());
        }
    }
}
