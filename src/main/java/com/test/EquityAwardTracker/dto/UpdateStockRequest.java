package com.test.EquityAwardTracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateStockRequest {
    private String stockSymbol;
    private BigDecimal price;
}
