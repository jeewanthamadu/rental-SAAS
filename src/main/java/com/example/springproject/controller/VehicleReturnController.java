package com.example.springproject.controller;

import com.example.springproject.model.VehicleReturn;
import com.example.springproject.service.VehicleReturnService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vehicle-returns")
@CrossOrigin(origins = "http://localhost:3000")
public class VehicleReturnController {

    private static final Logger logger = LoggerFactory.getLogger(VehicleReturnController.class);

    private final VehicleReturnService vehicleReturnService;

    public VehicleReturnController(VehicleReturnService vehicleReturnService) {
        this.vehicleReturnService = vehicleReturnService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllReturns() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<VehicleReturn> returns = vehicleReturnService.getAll();
            response.put("success", true);
            response.put("data", returns);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving returns", e);
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getReturnById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            response.put("success", true);
            response.put("data", vehicleReturnService.getById(id));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createReturn(@RequestBody VehicleReturn vehicleReturn) {
        logger.info("POST /api/vehicle-returns — processing return");
        Map<String, Object> response = new HashMap<>();
        try {
            VehicleReturn saved = vehicleReturnService.processReturn(vehicleReturn);
            response.put("success", true);
            response.put("data", saved);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error creating return", e);
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateReturn(@PathVariable Long id, @RequestBody VehicleReturn vehicleReturn) {
        Map<String, Object> response = new HashMap<>();
        try {
            response.put("success", true);
            response.put("data", vehicleReturnService.update(id, vehicleReturn));
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteReturn(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            vehicleReturnService.delete(id);
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
