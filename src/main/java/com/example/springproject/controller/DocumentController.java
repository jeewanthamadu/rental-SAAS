package com.example.springproject.controller;

import com.example.springproject.model.Customer;
import com.example.springproject.model.CustomerDocument;
import com.example.springproject.model.User;
import com.example.springproject.repository.CustomerDocumentRepository;
import com.example.springproject.repository.CustomerRepository;
import com.example.springproject.repository.UserRepository;
import com.example.springproject.service.AuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class DocumentController {

    private final CustomerDocumentRepository documentRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public DocumentController(CustomerDocumentRepository documentRepository,
                              CustomerRepository customerRepository,
                              UserRepository userRepository,
                              AuditService auditService) {
        this.documentRepository = documentRepository;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> list(
            Authentication authentication,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long rentalId
    ) {
        Map<String, Object> response = new HashMap<>();
        List<CustomerDocument> docs;
        if (rentalId != null) {
            docs = documentRepository.findByRentalId(rentalId);
        } else if (isStaff(authentication)) {
            docs = customerId != null
                    ? documentRepository.findByCustomerId(customerId)
                    : documentRepository.findAll();
        } else {
            Customer customer = resolveCustomer(authentication);
            docs = documentRepository.findByCustomerId(customer.getId());
        }
        response.put("success", true);
        response.put("data", docs);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody CustomerDocument doc,
                                                      Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!isStaff(authentication)) {
                doc.setCustomer(resolveCustomer(authentication));
            } else if (doc.getCustomer() == null || doc.getCustomer().getId() == null) {
                throw new IllegalArgumentException("Customer is required");
            } else {
                doc.setCustomer(customerRepository.findById(doc.getCustomer().getId())
                        .orElseThrow(() -> new IllegalArgumentException("Customer not found")));
            }
            if (doc.getDocType() == null || doc.getFileUrl() == null) {
                throw new IllegalArgumentException("docType and fileUrl are required");
            }
            CustomerDocument saved = documentRepository.save(doc);
            auditService.log("DOCUMENT_UPLOADED", "CustomerDocument", saved.getId(), saved.getDocType());
            response.put("success", true);
            response.put("data", saved);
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
            if ("ROLE_ADMIN".equals(a.getAuthority()) || "ROLE_STAFF".equals(a.getAuthority())) return true;
        }
        return false;
    }

    private Customer resolveCustomer(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return customerRepository.findByUserId(user.getId())
                .or(() -> customerRepository.findByEmail(user.getEmail()))
                .orElseThrow(() -> new IllegalArgumentException("Customer profile not found"));
    }
}
