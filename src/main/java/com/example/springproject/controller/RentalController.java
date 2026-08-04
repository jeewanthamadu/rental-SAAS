package com.example.springproject.controller;

import com.example.springproject.model.Rental;
import com.example.springproject.model.User;
import com.example.springproject.repository.UserRepository;
import com.example.springproject.service.RentalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rentals")
@CrossOrigin(origins = "http://localhost:3000")
public class RentalController {

    private static final Logger logger = LoggerFactory.getLogger(RentalController.class);

    private final RentalService rentalService;
    private final UserRepository userRepository;

    public RentalController(RentalService rentalService, UserRepository userRepository) {
        this.rentalService = rentalService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllRentals(
            Authentication authentication,
            @RequestParam(required = false) Boolean mine
    ) {
        logger.info("GET /api/rentals");
        Map<String, Object> response = new HashMap<>();
        try {
            boolean isAdmin = hasRole(authentication, "ROLE_ADMIN");
            List<Rental> rentals;

            if (!isAdmin || Boolean.TRUE.equals(mine)) {
                User user = userRepository.findByUsername(authentication.getName())
                        .orElseThrow(() -> new IllegalArgumentException("User not found"));
                rentals = rentalService.getForCustomerUser(user.getId());
                if (rentals.isEmpty()) {
                    rentals = rentalService.getByCustomerEmail(user.getEmail());
                }
            } else {
                rentals = rentalService.getAll();
            }

            // Mark overdue for display consistency
            rentals.forEach(r -> {
                if (rentalService.isOverdue(r)) {
                    r.setStatus("Overdue");
                }
            });

            response.put("success", true);
            response.put("data", rentals);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving rentals", e);
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getRentalById(@PathVariable Long id, Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        try {
            Rental rental = rentalService.getById(id);
            if (!canAccessRental(authentication, rental)) {
                response.put("success", false);
                response.put("error", "Access denied");
                return ResponseEntity.status(403).body(response);
            }
            response.put("success", true);
            response.put("data", rental);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createRental(@RequestBody Rental rental) {
        logger.info("POST /api/rentals");
        Map<String, Object> response = new HashMap<>();
        try {
            Rental saved = rentalService.create(rental);
            response.put("success", true);
            response.put("data", saved);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error creating rental", e);
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateRental(@PathVariable Long id, @RequestBody Rental rental) {
        Map<String, Object> response = new HashMap<>();
        try {
            Rental updated = rentalService.update(id, rental);
            response.put("success", true);
            response.put("data", updated);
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
    public ResponseEntity<Map<String, Object>> deleteRental(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            rentalService.delete(id);
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    private boolean hasRole(Authentication authentication, String role) {
        if (authentication == null) return false;
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (role.equals(authority.getAuthority())) return true;
        }
        return false;
    }

    private boolean canAccessRental(Authentication authentication, Rental rental) {
        if (hasRole(authentication, "ROLE_ADMIN")) return true;
        User user = userRepository.findByUsername(authentication.getName()).orElse(null);
        if (user == null || rental.getCustomer() == null) return false;
        if (rental.getCustomer().getUser() != null
                && user.getId().equals(rental.getCustomer().getUser().getId())) {
            return true;
        }
        return user.getEmail() != null
                && user.getEmail().equalsIgnoreCase(rental.getCustomer().getEmail());
    }
}
