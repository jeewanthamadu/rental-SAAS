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
@Table(name = "vehicles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Vehicle {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Vehicle name is required")
    @Column(nullable = false)
    private String name;
    
    @NotBlank(message = "Brand is required")
    @Column(nullable = false)
    private String brand;
    
    @NotBlank(message = "Model is required")
    @Column(nullable = false)
    private String model;
    
    @NotBlank(message = "License plate is required")
    @Column(nullable = false, unique = true)
    private String licensePlate;
    
    @NotNull(message = "Year is required")
    @Column(nullable = false)
    private Integer year;
    
    @NotBlank(message = "Color is required")
    @Column(nullable = false)
    private String color;
    
    @NotBlank(message = "Vehicle type is required")
    @Column(nullable = false)
    private String vehicleType; // Sedan, SUV, Hatchback, Coupe, Convertible, etc.
    
    @NotNull(message = "Number of seats is required")
    @Positive(message = "Seats must be positive")
    @Column(nullable = false)
    private Integer seats;
    
    @NotBlank(message = "Transmission is required")
    @Column(nullable = false)
    private String transmission; // Manual, Automatic
    
    @NotBlank(message = "Fuel type is required")
    @Column(nullable = false)
    private String fuelType; // Petrol, Diesel, Electric, Hybrid
    
    @NotNull(message = "Daily rate is required")
    @Positive(message = "Daily rate must be positive")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyRate;
    
    @Column(length = 1000)
    private String description;
    
    @Column(nullable = false)
    private String status = "Available"; // Available, Rented, Maintenance, Out of Service
    
    @Column
    private String features; // AC, GPS, Bluetooth, etc.
    
    @Column
    private String imageUrl;
    
    @Column
    private Integer mileage;
    
    @Column
    private String location; // Where the vehicle is located
}
