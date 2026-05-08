package com.test.EquityAwardTracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
public class EmployeeDashboardResponse {

    private List<HoldingResponse> holdings;
    private BigDecimal totalInvested;
    private BigDecimal totalCurrentValue;

    public EmployeeDashboardResponse(
            List<HoldingResponse> holdings,
            BigDecimal totalInvested,
            BigDecimal totalCurrentValue) {

        this.holdings = holdings;
        this.totalInvested = totalInvested;
        this.totalCurrentValue = totalCurrentValue;
    }
}
