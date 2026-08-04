package com.example.springproject.controller;

import com.example.springproject.model.Payment;
import com.example.springproject.service.PaymentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class PaymentController {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);
    private final PaymentService paymentService;
    
    @Autowired
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
        logger.info("PaymentController initialized");
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllPayments(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long rentalId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        logger.info("GET /api/payments - status: {}, rentalId: {}, startDate: {}, endDate: {}", 
                status, rentalId, startDate, endDate);
        try {
            List<Payment> payments;
            if (rentalId != null) {
                logger.debug("Filtering payments by rentalId: {}", rentalId);
                payments = paymentService.getPaymentsByRental(rentalId);
            } else if (status != null) {
                logger.debug("Filtering payments by status: {}", status);
                payments = paymentService.getPaymentsByStatus(status);
            } else if (startDate != null && endDate != null) {
                logger.debug("Filtering payments by date range: {} to {}", startDate, endDate);
                payments = paymentService.getPaymentsByDateRange(startDate, endDate);
            } else {
                logger.debug("Fetching all payments");
                payments = paymentService.getAllPayments();
            }
            
            logger.info("Successfully retrieved {} payments", payments.size());
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", payments);
            response.put("timestamp", java.time.Instant.now().toString());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving payments", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getPaymentById(@PathVariable Long id) {
        logger.info("GET /api/payments/{}", id);
        return paymentService.getPaymentById(id)
                .map(payment -> {
                    logger.info("Payment found: {} - Amount: {}, Rental: {}", id, 
                            payment.getAmount(),
                            payment.getRental() != null ? payment.getRental().getId() : "N/A");
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", true);
                    response.put("data", payment);
                    response.put("timestamp", java.time.Instant.now().toString());
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    logger.warn("Payment not found with id: {}", id);
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("error", "Payment not found");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                });
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createPayment(@Valid @RequestBody Payment payment) {
        logger.info("POST /api/payments - Creating payment - Amount: {}, Rental: {}", 
                payment.getAmount(),
                payment.getRental() != null ? payment.getRental().getId() : "N/A");
        try {
            Payment createdPayment = paymentService.createPayment(payment);
            logger.info("Payment created successfully with id: {} - Amount: {}", 
                    createdPayment.getId(), createdPayment.getAmount());
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", createdPayment);
            response.put("timestamp", java.time.Instant.now().toString());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            logger.error("Error creating payment", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updatePayment(@PathVariable Long id, @Valid @RequestBody Payment payment) {
        logger.info("PUT /api/payments/{} - Updating payment", id);
        try {
            Payment updatedPayment = paymentService.updatePayment(id, payment);
            logger.info("Payment updated successfully with id: {} - Amount: {}", 
                    updatedPayment.getId(), updatedPayment.getAmount());
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", updatedPayment);
            response.put("timestamp", java.time.Instant.now().toString());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.warn("Payment not found for update with id: {}", id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            logger.error("Error updating payment with id: {}", id, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deletePayment(@PathVariable Long id) {
        logger.info("DELETE /api/payments/{}", id);
        try {
            paymentService.deletePayment(id);
            logger.info("Payment deleted successfully with id: {}", id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Payment deleted successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.warn("Payment not found for deletion with id: {}", id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            logger.error("Error deleting payment with id: {}", id, e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
