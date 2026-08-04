package com.example.springproject.controller;

import com.example.springproject.model.WebsiteContent;
import com.example.springproject.repository.WebsiteContentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/website-content")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class WebsiteContentController {
    
    private final WebsiteContentRepository websiteContentRepository;
    
    @Autowired
    public WebsiteContentController(WebsiteContentRepository websiteContentRepository) {
        this.websiteContentRepository = websiteContentRepository;
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllContent(
            @RequestParam(required = false) String contentType) {
        List<WebsiteContent> content;
        if (contentType != null) {
            content = websiteContentRepository.findByContentType(contentType);
        } else {
            content = websiteContentRepository.findByActiveTrueOrderByDisplayOrderAsc();
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", content);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{sectionKey}")
    public ResponseEntity<Map<String, Object>> getContentByKey(@PathVariable String sectionKey) {
        return websiteContentRepository.findBySectionKey(sectionKey)
                .map(content -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("data", content);
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("error", "Content not found");
                    return ResponseEntity.status(404).body(response);
                });
    }
}
