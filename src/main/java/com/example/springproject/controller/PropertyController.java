package com.example.springproject.controller;

import com.example.springproject.model.Property;
import com.example.springproject.service.PropertyService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/properties")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class PropertyController {
    
    private final PropertyService propertyService;
    
    @Autowired
    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllProperties(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type) {
        List<Property> properties;
        if (status != null) {
            properties = propertyService.getPropertiesByStatus(status);
        } else if (type != null) {
            properties = propertyService.getPropertiesByType(type);
        } else {
            properties = propertyService.getAllProperties();
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", properties);
        response.put("timestamp", java.time.Instant.now().toString());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getPropertyById(@PathVariable Long id) {
        return propertyService.getPropertyById(id)
                .map(property -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("data", property);
                    response.put("timestamp", java.time.Instant.now().toString());
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("error", "Property not found");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                });
    }
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> createProperty(@Valid @RequestBody Property property) {
        try {
            Property createdProperty = propertyService.createProperty(property);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", createdProperty);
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
    public ResponseEntity<Map<String, Object>> updateProperty(@PathVariable Long id, @Valid @RequestBody Property property) {
        try {
            Property updatedProperty = propertyService.updateProperty(id, property);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", updatedProperty);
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
    public ResponseEntity<Map<String, Object>> deleteProperty(@PathVariable Long id) {
        try {
            propertyService.deleteProperty(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Property deleted successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
}
