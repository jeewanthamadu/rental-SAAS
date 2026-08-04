package com.example.springproject.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "website_content")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebsiteContent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Section key is required")
    @Column(nullable = false, unique = true)
    private String sectionKey; // e.g., "home-hero", "about-owners", "company-info"
    
    @NotBlank(message = "Title is required")
    @Column(nullable = false)
    private String title;
    
    @Column(length = 5000)
    private String content;
    
    @Column
    private String imageUrl;
    
    @Column
    private String buttonText;
    
    @Column
    private String buttonLink;
    
    @Column
    private Integer displayOrder;
    
    @Column(nullable = false)
    private Boolean active = true;
    
    @Column
    private String contentType; // hero, section, testimonial, feature, etc.
}
