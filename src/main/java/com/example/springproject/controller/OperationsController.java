package com.example.springproject.controller;

import com.example.springproject.model.AppSettings;
import com.example.springproject.model.Branch;
import com.example.springproject.repository.AppSettingsRepository;
import com.example.springproject.repository.AuditLogRepository;
import com.example.springproject.repository.BranchRepository;
import com.example.springproject.repository.NotificationRepository;
import com.example.springproject.service.AuditService;
import com.example.springproject.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class OperationsController {

    private final AppSettingsRepository settingsRepository;
    private final BranchRepository branchRepository;
    private final AuditLogRepository auditLogRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public OperationsController(AppSettingsRepository settingsRepository,
                                BranchRepository branchRepository,
                                AuditLogRepository auditLogRepository,
                                NotificationRepository notificationRepository,
                                NotificationService notificationService,
                                AuditService auditService) {
        this.settingsRepository = settingsRepository;
        this.branchRepository = branchRepository;
        this.auditLogRepository = auditLogRepository;
        this.notificationRepository = notificationRepository;
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    @GetMapping("/settings")
    public ResponseEntity<Map<String, Object>> getSettings() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", notificationService.settings());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/settings")
    public ResponseEntity<Map<String, Object>> updateSettings(@RequestBody AppSettings body) {
        Map<String, Object> response = new HashMap<>();
        AppSettings existing = notificationService.settings();
        if (body.getCompanyName() != null) existing.setCompanyName(body.getCompanyName());
        if (body.getSupportEmail() != null) existing.setSupportEmail(body.getSupportEmail());
        if (body.getSupportPhone() != null) existing.setSupportPhone(body.getSupportPhone());
        if (body.getCurrency() != null) existing.setCurrency(body.getCurrency());
        if (body.getTaxPercent() != null) existing.setTaxPercent(body.getTaxPercent());
        if (body.getDefaultDepositDays() != null) existing.setDefaultDepositDays(body.getDefaultDepositDays());
        if (body.getRentalTerms() != null) existing.setRentalTerms(body.getRentalTerms());
        if (body.getCancellationPolicy() != null) existing.setCancellationPolicy(body.getCancellationPolicy());
        if (body.getEmailNotificationsEnabled() != null) existing.setEmailNotificationsEnabled(body.getEmailNotificationsEnabled());
        if (body.getOnboardingCompleted() != null) existing.setOnboardingCompleted(body.getOnboardingCompleted());
        AppSettings saved = settingsRepository.save(existing);
        auditService.log("SETTINGS_UPDATED", "AppSettings", saved.getId(), saved.getCompanyName());
        response.put("success", true);
        response.put("data", saved);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/branches")
    public ResponseEntity<Map<String, Object>> branches() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", branchRepository.findAll());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/branches")
    public ResponseEntity<Map<String, Object>> createBranch(@RequestBody Branch branch) {
        Map<String, Object> response = new HashMap<>();
        Branch saved = branchRepository.save(branch);
        auditService.log("BRANCH_CREATED", "Branch", saved.getId(), saved.getName());
        response.put("success", true);
        response.put("data", saved);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/branches/{id}")
    public ResponseEntity<Map<String, Object>> updateBranch(@PathVariable Long id, @RequestBody Branch body) {
        Map<String, Object> response = new HashMap<>();
        Branch existing = branchRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Branch not found"));
        if (body.getName() != null) existing.setName(body.getName());
        if (body.getAddress() != null) existing.setAddress(body.getAddress());
        if (body.getCity() != null) existing.setCity(body.getCity());
        if (body.getPhone() != null) existing.setPhone(body.getPhone());
        if (body.getEmail() != null) existing.setEmail(body.getEmail());
        if (body.getActive() != null) existing.setActive(body.getActive());
        response.put("success", true);
        response.put("data", branchRepository.save(existing));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<Map<String, Object>> auditLogs() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", auditLogRepository.findTop100ByOrderByCreatedAtDesc());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/notifications")
    public ResponseEntity<Map<String, Object>> notifications() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", notificationRepository.findTop50ByOrderByCreatedAtDesc());
        return ResponseEntity.ok(response);
    }
}
