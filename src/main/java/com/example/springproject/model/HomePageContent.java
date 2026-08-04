package com.example.springproject.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "home_page_content")
@Data
public class HomePageContent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "section_key", unique = true, nullable = false)
    private String sectionKey; // hero, stats, features, etc.

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String subtitle;

    @Column(length = 2000)
    private String description;

    @Column(name = "button_text")
    private String buttonText;

    @Column(name = "button_link")
    private String buttonLink;

    @Column(name = "icon")
    private String icon;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "stat_number")
    private String statNumber;

    @Column(name = "stat_label")
    private String statLabel;

    @Column(name = "display_order")
    private Integer displayOrder;

    @Column(name = "active")
    private Boolean active = true;
}
