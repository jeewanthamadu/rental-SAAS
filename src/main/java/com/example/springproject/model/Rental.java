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
@Table(name = "rentals")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Rental {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Vehicle is required")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;
    
    @NotNull(message = "Customer is required")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @NotNull(message = "Rental date is required")
    @Column(nullable = false)
    private LocalDate rentalDate;
    
    @NotNull(message = "Return date is required")
    @Column(nullable = false)
    private LocalDate returnDate;
    
    @Column
    private LocalDate actualReturnDate;
    
    @NotNull(message = "Daily rate is required")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyRate;
    
    @NotNull(message = "Total days is required")
    @Column(nullable = false)
    private Integer totalDays;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal totalAmount;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal securityDeposit;
    
    @Column(nullable = false)
    private String status = "Active"; // Active, Completed, Cancelled, Overdue
    
    @Column
    private String pickupLocation;
    
    @Column
    private String dropoffLocation;
    
    @Column
    private Integer initialMileage;
    
    @Column
    private Integer returnMileage;
    
    @Column(length = 2000)
    private String notes;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
