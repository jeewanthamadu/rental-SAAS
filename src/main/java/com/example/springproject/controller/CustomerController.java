package com.example.springproject.controller;

import com.example.springproject.model.Customer;
import com.example.springproject.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "http://localhost:3000")
public class CustomerController {

    private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);

    @Autowired
    private CustomerRepository customerRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllCustomers() {
        logger.info("GET /api/customers - Fetching all customers");
        Map<String, Object> response = new HashMap<>();
        try {
            List<Customer> customers = customerRepository.findAll();
            logger.info("Successfully retrieved {} customers", customers.size());
            response.put("success", true);
            response.put("data", customers);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving customers", e);
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getCustomerById(@PathVariable Long id) {
        logger.info("GET /api/customers/{}", id);
        Map<String, Object> response = new HashMap<>();
        try {
            Customer customer = customerRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Customer not found"));
            logger.info("Customer found: {} - {} {}", id, customer.getFirstName(), customer.getLastName());
            response.put("success", true);
            response.put("data", customer);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.warn("Customer not found with id: {}", id);
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createCustomer(@RequestBody Customer customer) {
        logger.info("POST /api/customers - Creating customer: {} {} ({})", 
                customer.getFirstName(), customer.getLastName(), customer.getEmail());
        Map<String, Object> response = new HashMap<>();
        try {
            Customer savedCustomer = customerRepository.save(customer);
            logger.info("Customer created successfully with id: {} - {} {}", 
                    savedCustomer.getId(), savedCustomer.getFirstName(), savedCustomer.getLastName());
            response.put("success", true);
            response.put("data", savedCustomer);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error creating customer: {} {}", customer.getFirstName(), customer.getLastName(), e);
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateCustomer(@PathVariable Long id, @RequestBody Customer customer) {
        logger.info("PUT /api/customers/{} - Updating customer: {} {}", 
                id, customer.getFirstName(), customer.getLastName());
        Map<String, Object> response = new HashMap<>();
        try {
            if (!customerRepository.existsById(id)) {
                logger.warn("Customer not found for update with id: {}", id);
                response.put("success", false);
                response.put("error", "Customer not found");
                return ResponseEntity.notFound().build();
            }
            customer.setId(id);
            Customer updatedCustomer = customerRepository.save(customer);
            logger.info("Customer updated successfully with id: {} - {} {}", 
                    updatedCustomer.getId(), updatedCustomer.getFirstName(), updatedCustomer.getLastName());
            response.put("success", true);
            response.put("data", updatedCustomer);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error updating customer with id: {}", id, e);
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteCustomer(@PathVariable Long id) {
        logger.info("DELETE /api/customers/{}", id);
        Map<String, Object> response = new HashMap<>();
        try {
            if (!customerRepository.existsById(id)) {
                logger.warn("Customer not found for deletion with id: {}", id);
                response.put("success", false);
                response.put("error", "Customer not found");
                return ResponseEntity.notFound().build();
            }
            customerRepository.deleteById(id);
            logger.info("Customer deleted successfully with id: {}", id);
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error deleting customer with id: {}", id, e);
            response.put("success", false);
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
