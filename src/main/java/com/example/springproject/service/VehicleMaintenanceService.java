package com.example.springproject.service;

import com.example.springproject.model.Vehicle;
import com.example.springproject.model.VehicleMaintenance;
import com.example.springproject.repository.VehicleMaintenanceRepository;
import com.example.springproject.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
public class VehicleMaintenanceService {

    private final VehicleMaintenanceRepository repository;
    private final VehicleRepository vehicleRepository;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public VehicleMaintenanceService(VehicleMaintenanceRepository repository,
                                     VehicleRepository vehicleRepository,
                                     AuditService auditService,
                                     NotificationService notificationService) {
        this.repository = repository;
        this.vehicleRepository = vehicleRepository;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    public List<VehicleMaintenance> all() {
        return repository.findAll();
    }

    @Transactional
    public VehicleMaintenance create(VehicleMaintenance incoming) {
        Vehicle vehicle = vehicleRepository.findById(incoming.getVehicle().getId())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));
        incoming.setId(null);
        incoming.setVehicle(vehicle);
        if (incoming.getStatus() == null) incoming.setStatus("Pending");
        VehicleMaintenance saved = repository.save(incoming);

        String st = saved.getStatus().toUpperCase(Locale.ROOT);
        if ("PENDING".equals(st) || "IN PROGRESS".equals(st)) {
            vehicle.setStatus("Maintenance");
            vehicleRepository.save(vehicle);
        }
        auditService.log("MAINTENANCE_CREATED", "VehicleMaintenance", saved.getId(), saved.getTitle());
        notificationService.notify(
                notificationService.settings().getSupportEmail(),
                "Maintenance scheduled: " + vehicle.getName(),
                saved.getTitle() + " — " + saved.getPriority()
        );
        return saved;
    }

    @Transactional
    public VehicleMaintenance update(Long id, VehicleMaintenance incoming) {
        VehicleMaintenance existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Maintenance not found"));
        if (incoming.getTitle() != null) existing.setTitle(incoming.getTitle());
        if (incoming.getDescription() != null) existing.setDescription(incoming.getDescription());
        if (incoming.getPriority() != null) existing.setPriority(incoming.getPriority());
        if (incoming.getScheduledDate() != null) existing.setScheduledDate(incoming.getScheduledDate());
        if (incoming.getCost() != null) existing.setCost(incoming.getCost());
        if (incoming.getVendor() != null) existing.setVendor(incoming.getVendor());
        if (incoming.getNotes() != null) existing.setNotes(incoming.getNotes());

        if (incoming.getStatus() != null) {
            existing.setStatus(incoming.getStatus());
            Vehicle vehicle = existing.getVehicle();
            if ("Completed".equalsIgnoreCase(incoming.getStatus()) || "Cancelled".equalsIgnoreCase(incoming.getStatus())) {
                existing.setCompletedDate(LocalDate.now());
                // Free vehicle if no other open maintenance
                boolean stillOpen = repository.findByVehicleId(vehicle.getId()).stream()
                        .anyMatch(m -> !m.getId().equals(id)
                                && ("Pending".equalsIgnoreCase(m.getStatus()) || "In Progress".equalsIgnoreCase(m.getStatus())));
                if (!stillOpen && "Maintenance".equalsIgnoreCase(vehicle.getStatus())) {
                    vehicle.setStatus("Available");
                    vehicleRepository.save(vehicle);
                }
            } else {
                vehicle.setStatus("Maintenance");
                vehicleRepository.save(vehicle);
            }
        }
        VehicleMaintenance saved = repository.save(existing);
        auditService.log("MAINTENANCE_UPDATED", "VehicleMaintenance", id, saved.getStatus());
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
        auditService.log("MAINTENANCE_DELETED", "VehicleMaintenance", id, null);
    }
}
