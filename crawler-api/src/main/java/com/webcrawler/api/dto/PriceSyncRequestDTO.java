package com.webcrawler.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class PriceSyncRequestDTO {
    @NotNull
    private Long productUrlId;
    
    @NotNull
    @Positive
    private BigDecimal price;
}
