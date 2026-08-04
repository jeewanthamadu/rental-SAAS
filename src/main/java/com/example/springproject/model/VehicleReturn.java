package com.example.springproject.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "vehicle_returns")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleReturn {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Rental is required")
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "rental_id", nullable = false, unique = true)
    private Rental rental;
    
    @NotNull(message = "Return date is required")
    @Column(nullable = false)
    private LocalDate returnDate;
    
    @NotNull(message = "Return mileage is required")
    @Column(nullable = false)
    private Integer returnMileage;
    
    @Column(name = "vehicle_condition")
    private String condition; // Excellent, Good, Fair, Poor
    
    @Column
    private String damageDescription;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal damageCost;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal additionalCharges; // Fuel, cleaning, etc.
    
    @Column(precision = 10, scale = 2)
    private BigDecimal refundAmount;
    
    @Column
    private String returnLocation;
    
    @Column(length = 2000)
    private String notes;
    
    @Column(nullable = false)
    private LocalDateTime processedAt;
    
    @Column(nullable = false)
    private String status = "Pending"; // Pending, Completed, Under Review
    
    @PrePersist
    protected void onCreate() {
        processedAt = LocalDateTime.now();
    }
}
