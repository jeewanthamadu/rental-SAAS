package com.example.springproject.controller;

import com.example.springproject.model.Article;
import com.example.springproject.service.ArticleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/articles")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class ArticleController {
    
    private final ArticleService articleService;
    
    @Autowired
    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllArticles() {
        List<Article> articles = articleService.getAllArticles();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", articles);
        response.put("timestamp", java.time.Instant.now().toString());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getArticleById(@PathVariable Long id) {
        return articleService.getArticleById(id)
                .map(article -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("data", article);
                    response.put("timestamp", java.time.Instant.now().toString());
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("error", "Article not found");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                });
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<Map<String, Object>> getArticlesByCategory(@PathVariable String category) {
        List<Article> articles = articleService.getArticlesByCategory(category);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", articles);
        response.put("timestamp", java.time.Instant.now().toString());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchArticles(@RequestParam String title) {
        List<Article> articles = articleService.searchArticlesByTitle(title);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", articles);
        response.put("timestamp", java.time.Instant.now().toString());
        return ResponseEntity.ok(response);
    }
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> createArticle(@Valid @RequestBody Article article) {
        try {
            Article createdArticle = articleService.createArticle(article);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", createdArticle);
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
    public ResponseEntity<Map<String, Object>> updateArticle(@PathVariable Long id, @Valid @RequestBody Article article) {
        try {
            Article updatedArticle = articleService.updateArticle(id, article);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", updatedArticle);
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
    public ResponseEntity<Map<String, Object>> deleteArticle(@PathVariable Long id) {
        try {
            articleService.deleteArticle(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Article deleted successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
}
