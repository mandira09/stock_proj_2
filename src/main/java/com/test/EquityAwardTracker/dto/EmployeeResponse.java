package com.test.EquityAwardTracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeResponse {
    private String firstName;
    private String lastName;
    private String username;
    private String organizationName;
    private String adminName;
    private boolean active;
    private boolean canBuyStocks;
    private boolean canSellStocks;

}
