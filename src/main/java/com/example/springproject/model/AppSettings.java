package com.example.springproject.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "app_settings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String companyName = "DriveLane";

    @Column
    private String supportEmail = "support@drivelane.app";

    @Column
    private String supportPhone;

    @Column
    private String currency = "USD";

    @Column(precision = 5, scale = 2)
    private BigDecimal taxPercent = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal defaultDepositDays = new BigDecimal("2");

    @Column(length = 4000)
    private String rentalTerms = "Vehicle must be returned with the same fuel level. Late returns incur a full extra day charge. Security deposit is refunded after inspection.";

    @Column(length = 2000)
    private String cancellationPolicy = "Free cancellation up to 24 hours before pickup. Within 24 hours, one day fee applies.";

    @Column
    private Boolean emailNotificationsEnabled = true;

    @Column
    private Boolean onboardingCompleted = false;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void touch() {
        updatedAt = LocalDateTime.now();
    }
}
