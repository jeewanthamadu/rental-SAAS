package com.example.springproject.controller;

import com.example.springproject.model.VehicleMaintenance;
import com.example.springproject.service.VehicleMaintenanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/vehicle-maintenance")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class VehicleMaintenanceController {

    private final VehicleMaintenanceService service;

    public VehicleMaintenanceController(VehicleMaintenanceService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> list() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", service.all());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody VehicleMaintenance body) {
        Map<String, Object> response = new HashMap<>();
        try {
            response.put("success", true);
            response.put("data", service.create(body));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable Long id, @RequestBody VehicleMaintenance body) {
        Map<String, Object> response = new HashMap<>();
        try {
            response.put("success", true);
            response.put("data", service.update(id, body));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            service.delete(id);
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
