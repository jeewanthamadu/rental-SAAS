package com.example.springproject.controller;

import com.example.springproject.model.Lease;
import com.example.springproject.service.LeaseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leases")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class LeaseController {
    
    private final LeaseService leaseService;
    
    @Autowired
    public LeaseController(LeaseService leaseService) {
        this.leaseService = leaseService;
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllLeases(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long propertyId,
            @RequestParam(required = false) Long tenantId) {
        List<Lease> leases;
        if (propertyId != null) {
            leases = leaseService.getLeasesByProperty(propertyId);
        } else if (tenantId != null) {
            leases = leaseService.getLeasesByTenant(tenantId);
        } else if (status != null) {
            leases = leaseService.getLeasesByStatus(status);
        } else {
            leases = leaseService.getAllLeases();
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", leases);
        response.put("timestamp", java.time.Instant.now().toString());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getLeaseById(@PathVariable Long id) {
        return leaseService.getLeaseById(id)
                .map(lease -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("data", lease);
                    response.put("timestamp", java.time.Instant.now().toString());
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("error", "Lease not found");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                });
    }
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> createLease(@Valid @RequestBody Lease lease) {
        try {
            Lease createdLease = leaseService.createLease(lease);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", createdLease);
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
    public ResponseEntity<Map<String, Object>> updateLease(@PathVariable Long id, @Valid @RequestBody Lease lease) {
        try {
            Lease updatedLease = leaseService.updateLease(id, lease);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", updatedLease);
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
    public ResponseEntity<Map<String, Object>> deleteLease(@PathVariable Long id) {
        try {
            leaseService.deleteLease(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Lease deleted successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
}
