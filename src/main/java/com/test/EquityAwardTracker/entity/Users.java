package com.test.EquityAwardTracker.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "users")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "organization_id",
            foreignKey = @ForeignKey(name = "fk_user_org")
    )
    private Organization organization;

    @Column(nullable = false)
    private String userRole;

    @Column(nullable = false)
    private String firstName;

    private String lastName;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    private boolean isActive = true;

    private boolean canBuy = true;

    private boolean canSell = true;

    private boolean canTrade = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "reporting_admin_id",
            foreignKey = @ForeignKey(name = "fk_employee_admin")
    )
    private Users reportingAdmin;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", timezone = "Asia/Kolkata")
    private Instant createdAtInstant = Instant.now();

}
