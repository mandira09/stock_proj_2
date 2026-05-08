package com.test.EquityAwardTracker.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class HoldingResponse {

    private String stockName;
    private String stockCode;
    private int quantity;
    private BigDecimal investedPrice;   // avgBuyPrice * quantity
    private BigDecimal currentValue;    // current stock price * quantity

    public HoldingResponse(String stockName,
                           String stockCode,
                           int quantity,
                           BigDecimal investedPrice,
                           BigDecimal currentValue) {
        this.stockName = stockName;
        this.stockCode = stockCode;
        this.quantity = quantity;
        this.investedPrice = investedPrice;
        this.currentValue = currentValue;
    }

}