package com.example.springproject.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Rental is required")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "rental_id", nullable = false)
    private com.example.springproject.model.Rental rental;
    
    @NotNull(message = "Payment date is required")
    @Column(nullable = false)
    private LocalDate paymentDate;
    
    @NotNull(message = "Amount is required")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;
    
    @NotBlank(message = "Payment method is required")
    @Column(nullable = false)
    private String paymentMethod; // Cash, Check, Credit Card, Bank Transfer, Online
    
    @Column(nullable = false)
    private String status = "Pending"; // Pending, Completed, Failed, Refunded
    
    @Column
    private String referenceNumber;
    
    @Column
    private LocalDate dueDate;
    
    @Column(length = 1000)
    private String notes;
    
    @Column
    private String transactionId;
    
    @Column
    private BigDecimal lateFee;
    
    @Column
    private String paymentType; // Rental, Deposit, Late Fee, Damage, Fuel, Other
}
