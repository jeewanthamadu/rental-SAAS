package com.example.springproject.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "owners")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Owner {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Name is required")
    @Column(nullable = false)
    private String name;
    
    @Column
    private String position; // CEO, Founder, Manager, etc.
    
    @Column(length = 2000)
    private String bio;
    
    @Email
    @Column
    private String email;
    
    @Column
    private String phone;
    
    @Column
    private String imageUrl;
    
    @Column
    private String socialLinkedIn;
    
    @Column
    private String socialTwitter;
    
    @Column
    private Integer displayOrder;
    
    @Column(nullable = false)
    private Boolean active = true;
}
