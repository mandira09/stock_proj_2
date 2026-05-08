package com.test.EquityAwardTracker.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "employee_holdings", uniqueConstraints = {
        @UniqueConstraint(
                columnNames = {"employee_id", "stock_id"}
        )
})
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeHoldings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "employee_id",
            foreignKey = @ForeignKey(name = "fk_holding_user")
    )
    private Users employee;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "stock_id",
            foreignKey = @ForeignKey(name = "fk_holding_stock")
    )
    private Stock stock;

    private int quantity;

    private BigDecimal avgBuyPrice;

    private BigDecimal currentInvestedPrice;
}