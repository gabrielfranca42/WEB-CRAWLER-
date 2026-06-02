package com.webcrawler.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductRequestDTO {
    @NotBlank(message = "Nome do produto não pode ser vazio")
    private String name;

    @NotNull(message = "Preço alvo é obrigatório")
    @Positive(message = "Preço alvo deve ser positivo")
    private BigDecimal targetPrice;

    private List<ProductUrlRequestDTO> urls;

    @Data
    public static class ProductUrlRequestDTO {
        @NotBlank(message = "Nome da loja é obrigatório")
        private String storeName;
        @NotBlank(message = "URL é obrigatória")
        private String url;
    }
}
