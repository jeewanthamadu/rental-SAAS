package com.example.springproject.controller;

import com.example.springproject.model.PageContent;
import com.example.springproject.service.PageContentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/page-content")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class PageContentController {
    
    private final PageContentService pageContentService;
    
    @Autowired
    public PageContentController(PageContentService pageContentService) {
        this.pageContentService = pageContentService;
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllPageContent() {
        List<PageContent> pageContents = pageContentService.getAllPageContent();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", pageContents);
        response.put("timestamp", java.time.Instant.now().toString());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getPageContentById(@PathVariable Long id) {
        return pageContentService.getPageContentById(id)
                .map(pageContent -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("data", pageContent);
                    response.put("timestamp", java.time.Instant.now().toString());
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("error", "PageContent not found");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                });
    }
    
    @GetMapping("/key/{pageKey}")
    public ResponseEntity<Map<String, Object>> getPageContentByKey(@PathVariable String pageKey) {
        return pageContentService.getPageContentByKey(pageKey)
                .map(pageContent -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("data", pageContent);
                    response.put("timestamp", java.time.Instant.now().toString());
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("error", "PageContent not found for key: " + pageKey);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                });
    }
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> createPageContent(@Valid @RequestBody PageContent pageContent) {
        try {
            PageContent createdPageContent = pageContentService.createPageContent(pageContent);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", createdPageContent);
            response.put("timestamp", java.time.Instant.now().toString());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updatePageContent(@PathVariable Long id, @Valid @RequestBody PageContent pageContent) {
        try {
            PageContent updatedPageContent = pageContentService.updatePageContent(id, pageContent);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", updatedPageContent);
            response.put("timestamp", java.time.Instant.now().toString());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deletePageContent(@PathVariable Long id) {
        try {
            pageContentService.deletePageContent(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "PageContent deleted successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
}
