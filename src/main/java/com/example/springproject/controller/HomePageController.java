package com.example.springproject.controller;

import com.example.springproject.model.HomePageContent;
import com.example.springproject.model.Testimonial;
import com.example.springproject.repository.HomePageContentRepository;
import com.example.springproject.repository.TestimonialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/homepage")
@CrossOrigin(origins = "http://localhost:3000")
public class HomePageController {

    @Autowired
    private HomePageContentRepository homePageContentRepository;

    @Autowired
    private TestimonialRepository testimonialRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getHomePageContent() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<HomePageContent> content = homePageContentRepository.findByActiveTrueOrderByDisplayOrder();
            response.put("success", true);
            response.put("data", content);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/section/{sectionKey}")
    public ResponseEntity<Map<String, Object>> getSectionContent(@PathVariable String sectionKey) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<HomePageContent> content = homePageContentRepository.findBySectionKeyContaining(sectionKey);
            response.put("success", true);
            response.put("data", content);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/testimonials")
    public ResponseEntity<Map<String, Object>> getTestimonials() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Testimonial> testimonials = testimonialRepository.findByActiveTrueOrderByDisplayOrder();
            response.put("success", true);
            response.put("data", testimonials);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping("/content")
    public ResponseEntity<Map<String, Object>> createContent(@RequestBody HomePageContent content) {
        Map<String, Object> response = new HashMap<>();
        try {
            HomePageContent saved = homePageContentRepository.save(content);
            response.put("success", true);
            response.put("data", saved);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/content/{id}")
    public ResponseEntity<Map<String, Object>> updateContent(@PathVariable Long id, @RequestBody HomePageContent content) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!homePageContentRepository.existsById(id)) {
                response.put("success", false);
                response.put("error", "Content not found");
                return ResponseEntity.notFound().build();
            }
            content.setId(id);
            HomePageContent updated = homePageContentRepository.save(content);
            response.put("success", true);
            response.put("data", updated);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/content/{id}")
    public ResponseEntity<Map<String, Object>> deleteContent(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            homePageContentRepository.deleteById(id);
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/testimonial")
    public ResponseEntity<Map<String, Object>> createTestimonial(@RequestBody Testimonial testimonial) {
        Map<String, Object> response = new HashMap<>();
        try {
            Testimonial saved = testimonialRepository.save(testimonial);
            response.put("success", true);
            response.put("data", saved);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/testimonial/{id}")
    public ResponseEntity<Map<String, Object>> updateTestimonial(@PathVariable Long id, @RequestBody Testimonial testimonial) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!testimonialRepository.existsById(id)) {
                response.put("success", false);
                response.put("error", "Testimonial not found");
                return ResponseEntity.notFound().build();
            }
            testimonial.setId(id);
            Testimonial updated = testimonialRepository.save(testimonial);
            response.put("success", true);
            response.put("data", updated);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/testimonial/{id}")
    public ResponseEntity<Map<String, Object>> deleteTestimonial(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            testimonialRepository.deleteById(id);
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
