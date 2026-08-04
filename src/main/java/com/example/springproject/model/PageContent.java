package com.example.springproject.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "page_content")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageContent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Page key is required")
    @Column(nullable = false, unique = true)
    private String pageKey; // e.g., "home", "page-two"
    
    @NotBlank(message = "Title is required")
    @Column(nullable = false)
    private String title;
    
    @Column(length = 1000)
    private String description;
    
    @Column(length = 100)
    private String buttonText;
    
    @Column(length = 200)
    private String buttonLink;
    
    @Column(length = 100)
    private String iconType; // e.g., "home", "shield", "star"
    
    @Column(length = 100)
    private String backgroundColor; // e.g., "from-blue-50 to-indigo-100"
    
    @Column(length = 100)
    private String iconColor; // e.g., "blue"
    
    @Column(length = 500)
    private String footerText;
    
    @Column(nullable = false)
    private Boolean active = true;
}
