package com.example.springproject.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "leases")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Lease {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Property is required")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;
    
    @NotNull(message = "Tenant is required")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;
    
    @NotNull(message = "Start date is required")
    @Column(nullable = false)
    private LocalDate startDate;
    
    @NotNull(message = "End date is required")
    @Column(nullable = false)
    private LocalDate endDate;
    
    @NotNull(message = "Monthly rent is required")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyRent;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal securityDeposit;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal petDeposit;
    
    @Column
    private Integer leaseTermMonths;
    
    @Column(nullable = false)
    private String status = "Active"; // Active, Expired, Terminated, Renewed
    
    @Column
    private LocalDate renewalDate;
    
    @Column(length = 2000)
    private String terms;
    
    @Column
    private String paymentDay; // Day of month when rent is due
    
    @Column
    private BigDecimal lateFee;
    
    @Column
    private Integer gracePeriodDays;
    
    @Column
    private String notes;
}
