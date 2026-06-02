package com.webcrawler.api.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class ProductResponseDTO {
    private Long id;
    private String name;
    private BigDecimal targetPrice;
    private Boolean active;
    private List<ProductUrlResponseDTO> urls;

    @Data
    @Builder
    public static class ProductUrlResponseDTO {
        private Long id;
        private String storeName;
        private String url;
    }
}
