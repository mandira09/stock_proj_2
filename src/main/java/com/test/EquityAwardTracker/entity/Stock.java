package com.test.EquityAwardTracker.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "stocks",
uniqueConstraints = {
        @UniqueConstraint(
                name = "fk_stock_symbol",
                columnNames = "stock_symbol"
        ),
        @UniqueConstraint(
                name = "fk_stock_name",
                columnNames = "stock_name"
        )
})
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "organization_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_stock_org")
    )
    private Organization organization;

    @Column(nullable = false)
    private String stockName;

    private String stockSymbol;

    @Column(nullable = false)
    private BigDecimal currentPrice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "created_by_admin_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_stock_admin")
    )
    private Users createdByAdmin;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", timezone = "Asia/Kolkata")
    private Instant createdAt = Instant.now();

}
