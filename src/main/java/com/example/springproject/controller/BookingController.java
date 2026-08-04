package com.example.springproject.controller;

import com.example.springproject.model.BookingRequest;
import com.example.springproject.model.Customer;
import com.example.springproject.model.User;
import com.example.springproject.repository.CustomerRepository;
import com.example.springproject.repository.UserRepository;
import com.example.springproject.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class BookingController {

    private final BookingService bookingService;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;

    public BookingController(BookingService bookingService,
                             UserRepository userRepository,
                             CustomerRepository customerRepository) {
        this.bookingService = bookingService;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
    }

    @GetMapping("/availability")
    public ResponseEntity<Map<String, Object>> availability(
            @RequestParam Long vehicleId,
            @RequestParam String start,
            @RequestParam String end
    ) {
        Map<String, Object> response = new HashMap<>();
        boolean ok = bookingService.isVehicleAvailable(
                vehicleId, LocalDate.parse(start), LocalDate.parse(end));
        response.put("success", true);
        response.put("available", ok);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> list(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<BookingRequest> data;
            if (isStaff(authentication)) {
                data = bookingService.all();
            } else {
                Customer customer = resolveCustomer(authentication);
                data = bookingService.forCustomer(customer.getId());
            }
            response.put("success", true);
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody BookingRequest request,
                                                      Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!isStaff(authentication)) {
                Customer customer = resolveCustomer(authentication);
                request.setCustomer(customer);
            }
            BookingRequest saved = bookingService.create(request);
            response.put("success", true);
            response.put("data", saved);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Map<String, Object>> approve(@PathVariable Long id,
                                                       @RequestBody(required = false) Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            String notes = body != null ? body.get("adminNotes") : null;
            response.put("success", true);
            response.put("data", bookingService.approve(id, notes));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<Map<String, Object>> reject(@PathVariable Long id,
                                                      @RequestBody(required = false) Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            String notes = body != null ? body.get("adminNotes") : null;
            response.put("success", true);
            response.put("data", bookingService.reject(id, notes));
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    private boolean isStaff(Authentication authentication) {
        if (authentication == null) return false;
        for (GrantedAuthority a : authentication.getAuthorities()) {
            String auth = a.getAuthority();
            if ("ROLE_ADMIN".equals(auth) || "ROLE_STAFF".equals(auth)) return true;
        }
        return false;
    }

    private Customer resolveCustomer(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return customerRepository.findByUserId(user.getId())
                .or(() -> customerRepository.findByEmail(user.getEmail()))
                .orElseThrow(() -> new IllegalArgumentException(
                        "No customer profile linked to your account. Contact support."));
    }
}
