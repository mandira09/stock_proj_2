package com.test.EquityAwardTracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateStockRequest {
    private String stockName;
    private String stockSymbol;
    private BigDecimal currentProoce;
}
