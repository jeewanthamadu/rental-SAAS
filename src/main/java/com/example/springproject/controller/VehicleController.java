package com.example.springproject.controller;

import com.example.springproject.model.Vehicle;
import com.example.springproject.repository.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vehicles")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class VehicleController {
    
    private static final Logger logger = LoggerFactory.getLogger(VehicleController.class);
    private final VehicleRepository vehicleRepository;
    
    @Autowired
    public VehicleController(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
        logger.info("VehicleController initialized");
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllVehicles(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type) {
        logger.info("GET /api/vehicles - status: {}, type: {}", status, type);
        try {
            List<Vehicle> vehicles;
            if (status != null) {
                logger.debug("Filtering vehicles by status: {}", status);
                vehicles = vehicleRepository.findByStatus(status);
            } else if (type != null) {
                logger.debug("Filtering vehicles by type: {}", type);
                vehicles = vehicleRepository.findByVehicleType(type);
            } else {
                logger.debug("Fetching all vehicles");
                vehicles = vehicleRepository.findAll();
            }
            
            logger.info("Successfully retrieved {} vehicles", vehicles.size());
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", vehicles);
            response.put("timestamp", java.time.Instant.now().toString());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving vehicles", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getVehicleById(@PathVariable Long id) {
        logger.info("GET /api/vehicles/{}", id);
        try {
            return vehicleRepository.findById(id)
                    .map(vehicle -> {
                        logger.info("Vehicle found: {} - {} {}", id, vehicle.getBrand(), vehicle.getModel());
                        Map<String, Object> response = new HashMap<>();
                        response.put("success", true);
                        response.put("data", vehicle);
                        return ResponseEntity.ok(response);
                    })
                    .orElseGet(() -> {
                        logger.warn("Vehicle not found with id: {}", id);
                        Map<String, Object> response = new HashMap<>();
                        response.put("success", false);
                        response.put("error", "Vehicle not found");
                        return ResponseEntity.status(404).body(response);
                    });
        } catch (Exception e) {
            logger.error("Error retrieving vehicle with id: {}", id, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createVehicle(@RequestBody Vehicle vehicle) {
        logger.info("POST /api/vehicles - Creating vehicle: {} {} ({})", 
                vehicle.getBrand(), vehicle.getModel(), vehicle.getLicensePlate());
        Map<String, Object> response = new HashMap<>();
        try {
            Vehicle savedVehicle = vehicleRepository.save(vehicle);
            logger.info("Vehicle created successfully with id: {} - {} {}", 
                    savedVehicle.getId(), savedVehicle.getBrand(), savedVehicle.getModel());
            response.put("success", true);
            response.put("data", savedVehicle);
            response.put("timestamp", java.time.Instant.now().toString());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error creating vehicle: {} {}", vehicle.getBrand(), vehicle.getModel(), e);
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateVehicle(@PathVariable Long id, @RequestBody Vehicle vehicle) {
        logger.info("PUT /api/vehicles/{} - Updating vehicle: {} {}", 
                id, vehicle.getBrand(), vehicle.getModel());
        Map<String, Object> response = new HashMap<>();
        try {
            if (!vehicleRepository.existsById(id)) {
                logger.warn("Vehicle not found for update with id: {}", id);
                response.put("success", false);
                response.put("error", "Vehicle not found");
                return ResponseEntity.notFound().build();
            }
            vehicle.setId(id);
            Vehicle updatedVehicle = vehicleRepository.save(vehicle);
            logger.info("Vehicle updated successfully with id: {} - {} {}", 
                    updatedVehicle.getId(), updatedVehicle.getBrand(), updatedVehicle.getModel());
            response.put("success", true);
            response.put("data", updatedVehicle);
            response.put("timestamp", java.time.Instant.now().toString());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error updating vehicle with id: {}", id, e);
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteVehicle(@PathVariable Long id) {
        logger.info("DELETE /api/vehicles/{}", id);
        Map<String, Object> response = new HashMap<>();
        try {
            if (!vehicleRepository.existsById(id)) {
                logger.warn("Vehicle not found for deletion with id: {}", id);
                response.put("success", false);
                response.put("error", "Vehicle not found");
                return ResponseEntity.notFound().build();
            }
            vehicleRepository.deleteById(id);
            logger.info("Vehicle deleted successfully with id: {}", id);
            response.put("success", true);
            response.put("timestamp", java.time.Instant.now().toString());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error deleting vehicle with id: {}", id, e);
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
