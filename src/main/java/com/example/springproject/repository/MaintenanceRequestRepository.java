package com.example.springproject.repository;

import com.example.springproject.model.MaintenanceRequest;
import com.example.springproject.model.Property;
import com.example.springproject.model.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequest, Long> {
    List<MaintenanceRequest> findByProperty(Property property);
    List<MaintenanceRequest> findByTenant(Tenant tenant);
    List<MaintenanceRequest> findByStatus(String status);
    List<MaintenanceRequest> findByPriority(String priority);
    List<MaintenanceRequest> findByStatusAndPriority(String status, String priority);
}
