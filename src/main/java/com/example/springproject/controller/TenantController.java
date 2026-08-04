package com.example.springproject.controller;

import com.example.springproject.model.Tenant;
import com.example.springproject.service.TenantService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tenants")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class TenantController {
    
    private final TenantService tenantService;
    
    @Autowired
    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllTenants(
            @RequestParam(required = false) String status) {
        List<Tenant> tenants = status != null 
            ? tenantService.getTenantsByStatus(status) 
            : tenantService.getAllTenants();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", tenants);
        response.put("timestamp", java.time.Instant.now().toString());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getTenantById(@PathVariable Long id) {
        return tenantService.getTenantById(id)
                .map(tenant -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("data", tenant);
                    response.put("timestamp", java.time.Instant.now().toString());
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("error", "Tenant not found");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                });
    }
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> createTenant(@Valid @RequestBody Tenant tenant) {
        try {
            Tenant createdTenant = tenantService.createTenant(tenant);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", createdTenant);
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
    public ResponseEntity<Map<String, Object>> updateTenant(@PathVariable Long id, @Valid @RequestBody Tenant tenant) {
        try {
            Tenant updatedTenant = tenantService.updateTenant(id, tenant);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", updatedTenant);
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
    public ResponseEntity<Map<String, Object>> deleteTenant(@PathVariable Long id) {
        try {
            tenantService.deleteTenant(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Tenant deleted successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
}
