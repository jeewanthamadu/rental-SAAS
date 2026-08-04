package com.example.springproject.service;

import com.example.springproject.model.Tenant;
import com.example.springproject.repository.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TenantService {
    
    private final TenantRepository tenantRepository;
    
    @Autowired
    public TenantService(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }
    
    public List<Tenant> getAllTenants() {
        return tenantRepository.findAll();
    }
    
    public Optional<Tenant> getTenantById(Long id) {
        return tenantRepository.findById(id);
    }
    
    public Optional<Tenant> getTenantByEmail(String email) {
        return tenantRepository.findByEmail(email);
    }
    
    public List<Tenant> getTenantsByStatus(String status) {
        return tenantRepository.findByStatus(status);
    }
    
    public Tenant createTenant(Tenant tenant) {
        return tenantRepository.save(tenant);
    }
    
    public Tenant updateTenant(Long id, Tenant tenant) {
        return tenantRepository.findById(id)
                .map(existing -> {
                    existing.setFirstName(tenant.getFirstName());
                    existing.setLastName(tenant.getLastName());
                    existing.setEmail(tenant.getEmail());
                    existing.setPhone(tenant.getPhone());
                    existing.setAlternatePhone(tenant.getAlternatePhone());
                    existing.setDateOfBirth(tenant.getDateOfBirth());
                    existing.setEmergencyContactName(tenant.getEmergencyContactName());
                    existing.setEmergencyContactPhone(tenant.getEmergencyContactPhone());
                    existing.setAddress(tenant.getAddress());
                    existing.setCity(tenant.getCity());
                    existing.setState(tenant.getState());
                    existing.setZipCode(tenant.getZipCode());
                    existing.setEmploymentStatus(tenant.getEmploymentStatus());
                    existing.setEmployerName(tenant.getEmployerName());
                    existing.setEmployerPhone(tenant.getEmployerPhone());
                    existing.setNotes(tenant.getNotes());
                    existing.setStatus(tenant.getStatus());
                    return tenantRepository.save(existing);
                })
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found with id: " + id));
    }
    
    public void deleteTenant(Long id) {
        if (!tenantRepository.existsById(id)) {
            throw new IllegalArgumentException("Tenant not found with id: " + id);
        }
        tenantRepository.deleteById(id);
    }
}
