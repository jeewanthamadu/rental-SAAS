package com.example.springproject.service;

import com.example.springproject.model.MaintenanceRequest;
import com.example.springproject.model.Property;
import com.example.springproject.model.Tenant;
import com.example.springproject.repository.MaintenanceRequestRepository;
import com.example.springproject.repository.PropertyRepository;
import com.example.springproject.repository.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MaintenanceRequestService {
    
    private final MaintenanceRequestRepository maintenanceRequestRepository;
    private final PropertyRepository propertyRepository;
    private final TenantRepository tenantRepository;
    
    @Autowired
    public MaintenanceRequestService(MaintenanceRequestRepository maintenanceRequestRepository,
                                   PropertyRepository propertyRepository,
                                   TenantRepository tenantRepository) {
        this.maintenanceRequestRepository = maintenanceRequestRepository;
        this.propertyRepository = propertyRepository;
        this.tenantRepository = tenantRepository;
    }
    
    public List<MaintenanceRequest> getAllMaintenanceRequests() {
        return maintenanceRequestRepository.findAll();
    }
    
    public Optional<MaintenanceRequest> getMaintenanceRequestById(Long id) {
        return maintenanceRequestRepository.findById(id);
    }
    
    public List<MaintenanceRequest> getMaintenanceRequestsByProperty(Long propertyId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("Property not found"));
        return maintenanceRequestRepository.findByProperty(property);
    }
    
    public List<MaintenanceRequest> getMaintenanceRequestsByStatus(String status) {
        return maintenanceRequestRepository.findByStatus(status);
    }
    
    public List<MaintenanceRequest> getMaintenanceRequestsByPriority(String priority) {
        return maintenanceRequestRepository.findByPriority(priority);
    }
    
    public MaintenanceRequest createMaintenanceRequest(MaintenanceRequest request) {
        if (!propertyRepository.existsById(request.getProperty().getId())) {
            throw new IllegalArgumentException("Property not found");
        }
        if (request.getTenant() != null && !tenantRepository.existsById(request.getTenant().getId())) {
            throw new IllegalArgumentException("Tenant not found");
        }
        return maintenanceRequestRepository.save(request);
    }
    
    public MaintenanceRequest updateMaintenanceRequest(Long id, MaintenanceRequest request) {
        return maintenanceRequestRepository.findById(id)
                .map(existing -> {
                    existing.setProperty(request.getProperty());
                    existing.setTenant(request.getTenant());
                    existing.setTitle(request.getTitle());
                    existing.setDescription(request.getDescription());
                    existing.setPriority(request.getPriority());
                    existing.setStatus(request.getStatus());
                    existing.setScheduledDate(request.getScheduledDate());
                    existing.setCompletedDate(request.getCompletedDate());
                    existing.setCategory(request.getCategory());
                    existing.setEstimatedCost(request.getEstimatedCost());
                    existing.setActualCost(request.getActualCost());
                    existing.setAssignedTo(request.getAssignedTo());
                    existing.setNotes(request.getNotes());
                    existing.setImageUrl(request.getImageUrl());
                    return maintenanceRequestRepository.save(existing);
                })
                .orElseThrow(() -> new IllegalArgumentException("MaintenanceRequest not found with id: " + id));
    }
    
    public void deleteMaintenanceRequest(Long id) {
        if (!maintenanceRequestRepository.existsById(id)) {
            throw new IllegalArgumentException("MaintenanceRequest not found with id: " + id);
        }
        maintenanceRequestRepository.deleteById(id);
    }
}
