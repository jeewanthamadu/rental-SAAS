package com.example.springproject.controller;

import com.example.springproject.model.MaintenanceRequest;
import com.example.springproject.service.MaintenanceRequestService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/maintenance-requests")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class MaintenanceRequestController {
    
    private final MaintenanceRequestService maintenanceRequestService;
    
    @Autowired
    public MaintenanceRequestController(MaintenanceRequestService maintenanceRequestService) {
        this.maintenanceRequestService = maintenanceRequestService;
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllMaintenanceRequests(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) Long propertyId) {
        List<MaintenanceRequest> requests;
        if (propertyId != null) {
            requests = maintenanceRequestService.getMaintenanceRequestsByProperty(propertyId);
        } else if (status != null && priority != null) {
            requests = maintenanceRequestService.getAllMaintenanceRequests()
                    .stream()
                    .filter(r -> r.getStatus().equals(status) && r.getPriority().equals(priority))
                    .toList();
        } else if (status != null) {
            requests = maintenanceRequestService.getMaintenanceRequestsByStatus(status);
        } else if (priority != null) {
            requests = maintenanceRequestService.getMaintenanceRequestsByPriority(priority);
        } else {
            requests = maintenanceRequestService.getAllMaintenanceRequests();
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", requests);
        response.put("timestamp", java.time.Instant.now().toString());
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getMaintenanceRequestById(@PathVariable Long id) {
        return maintenanceRequestService.getMaintenanceRequestById(id)
                .map(request -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("data", request);
                    response.put("timestamp", java.time.Instant.now().toString());
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("error", "MaintenanceRequest not found");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                });
    }
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> createMaintenanceRequest(@Valid @RequestBody MaintenanceRequest request) {
        try {
            MaintenanceRequest createdRequest = maintenanceRequestService.createMaintenanceRequest(request);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", createdRequest);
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
    public ResponseEntity<Map<String, Object>> updateMaintenanceRequest(@PathVariable Long id, @Valid @RequestBody MaintenanceRequest request) {
        try {
            MaintenanceRequest updatedRequest = maintenanceRequestService.updateMaintenanceRequest(id, request);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", updatedRequest);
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
    public ResponseEntity<Map<String, Object>> deleteMaintenanceRequest(@PathVariable Long id) {
        try {
            maintenanceRequestService.deleteMaintenanceRequest(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "MaintenanceRequest deleted successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
}
