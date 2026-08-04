package com.example.springproject.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "properties")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Property {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Property name is required")
    @Column(nullable = false)
    private String name;
    
    @NotBlank(message = "Address is required")
    @Column(nullable = false)
    private String address;
    
    @NotBlank(message = "City is required")
    @Column(nullable = false)
    private String city;
    
    @NotBlank(message = "State is required")
    @Column(nullable = false)
    private String state;
    
    @NotBlank(message = "Zip code is required")
    @Column(nullable = false)
    private String zipCode;
    
    @NotBlank(message = "Property type is required")
    @Column(nullable = false)
    private String propertyType; // Apartment, House, Condo, etc.
    
    @NotNull(message = "Number of bedrooms is required")
    @Positive(message = "Bedrooms must be positive")
    @Column(nullable = false)
    private Integer bedrooms;
    
    @NotNull(message = "Number of bathrooms is required")
    @Positive(message = "Bathrooms must be positive")
    @Column(nullable = false)
    private Integer bathrooms;
    
    @NotNull(message = "Square footage is required")
    @Positive(message = "Square footage must be positive")
    @Column(nullable = false)
    private Integer squareFootage;
    
    @NotNull(message = "Monthly rent is required")
    @Positive(message = "Rent must be positive")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyRent;
    
    @Column(length = 1000)
    private String description;
    
    @Column(nullable = false)
    private String status = "Available"; // Available, Rented, Maintenance, Sold
    
    @Column
    private String amenities; // Comma-separated list
    
    @Column
    private String imageUrl;
}
