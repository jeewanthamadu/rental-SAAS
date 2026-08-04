package com.example.springproject.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "maintenance_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MaintenanceRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Property is required")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tenant_id")
    private Tenant tenant;
    
    @NotBlank(message = "Title is required")
    @Column(nullable = false)
    private String title;
    
    @NotBlank(message = "Description is required")
    @Column(nullable = false, length = 2000)
    private String description;
    
    @Column(nullable = false)
    private String priority = "Medium"; // Low, Medium, High, Emergency
    
    @Column(nullable = false)
    private String status = "Open"; // Open, In Progress, Completed, Cancelled
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    @Column
    private LocalDate scheduledDate;
    
    @Column
    private LocalDate completedDate;
    
    @Column
    private String category; // Plumbing, Electrical, HVAC, Appliances, Structural, Other
    
    @Column(precision = 10, scale = 2)
    private BigDecimal estimatedCost;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal actualCost;
    
    @Column
    private String assignedTo; // Vendor/Contractor name
    
    @Column(length = 2000)
    private String notes;
    
    @Column
    private String imageUrl;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
