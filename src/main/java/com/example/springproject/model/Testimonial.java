package com.example.springproject.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "testimonials")
@Data
public class Testimonial {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String role;

    @Column(length = 1000, nullable = false)
    private String comment;

    @Column(nullable = false)
    private Integer rating = 5;

    @Column(name = "avatar")
    private String avatar;

    @Column(name = "active")
    private Boolean active = true;

    @Column(name = "display_order")
    private Integer displayOrder;
}
