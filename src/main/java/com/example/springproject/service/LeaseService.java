package com.example.springproject.service;

import com.example.springproject.model.Lease;
import com.example.springproject.model.Property;
import com.example.springproject.model.Tenant;
import com.example.springproject.repository.LeaseRepository;
import com.example.springproject.repository.PropertyRepository;
import com.example.springproject.repository.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class LeaseService {
    
    private final LeaseRepository leaseRepository;
    private final PropertyRepository propertyRepository;
    private final TenantRepository tenantRepository;
    
    @Autowired
    public LeaseService(LeaseRepository leaseRepository, 
                       PropertyRepository propertyRepository,
                       TenantRepository tenantRepository) {
        this.leaseRepository = leaseRepository;
        this.propertyRepository = propertyRepository;
        this.tenantRepository = tenantRepository;
    }
    
    public List<Lease> getAllLeases() {
        return leaseRepository.findAll();
    }
    
    public Optional<Lease> getLeaseById(Long id) {
        return leaseRepository.findById(id);
    }
    
    public List<Lease> getLeasesByProperty(Long propertyId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("Property not found"));
        return leaseRepository.findByProperty(property);
    }
    
    public List<Lease> getLeasesByTenant(Long tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
        return leaseRepository.findByTenant(tenant);
    }
    
    public List<Lease> getLeasesByStatus(String status) {
        return leaseRepository.findByStatus(status);
    }
    
    public List<Lease> getExpiringLeases(LocalDate beforeDate) {
        return leaseRepository.findByEndDateBeforeAndStatus(beforeDate, "Active");
    }
    
    public Lease createLease(Lease lease) {
        // Verify property and tenant exist
        if (!propertyRepository.existsById(lease.getProperty().getId())) {
            throw new IllegalArgumentException("Property not found");
        }
        if (!tenantRepository.existsById(lease.getTenant().getId())) {
            throw new IllegalArgumentException("Tenant not found");
        }
        return leaseRepository.save(lease);
    }
    
    public Lease updateLease(Long id, Lease lease) {
        return leaseRepository.findById(id)
                .map(existing -> {
                    existing.setProperty(lease.getProperty());
                    existing.setTenant(lease.getTenant());
                    existing.setStartDate(lease.getStartDate());
                    existing.setEndDate(lease.getEndDate());
                    existing.setMonthlyRent(lease.getMonthlyRent());
                    existing.setSecurityDeposit(lease.getSecurityDeposit());
                    existing.setPetDeposit(lease.getPetDeposit());
                    existing.setLeaseTermMonths(lease.getLeaseTermMonths());
                    existing.setStatus(lease.getStatus());
                    existing.setRenewalDate(lease.getRenewalDate());
                    existing.setTerms(lease.getTerms());
                    existing.setPaymentDay(lease.getPaymentDay());
                    existing.setLateFee(lease.getLateFee());
                    existing.setGracePeriodDays(lease.getGracePeriodDays());
                    existing.setNotes(lease.getNotes());
                    return leaseRepository.save(existing);
                })
                .orElseThrow(() -> new IllegalArgumentException("Lease not found with id: " + id));
    }
    
    public void deleteLease(Long id) {
        if (!leaseRepository.existsById(id)) {
            throw new IllegalArgumentException("Lease not found with id: " + id);
        }
        leaseRepository.deleteById(id);
    }
}
