package com.example.springproject.repository;

import com.example.springproject.model.Lease;
import com.example.springproject.model.Property;
import com.example.springproject.model.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LeaseRepository extends JpaRepository<Lease, Long> {
    List<Lease> findByProperty(Property property);
    List<Lease> findByTenant(Tenant tenant);
    List<Lease> findByStatus(String status);
    Optional<Lease> findByPropertyAndStatus(Property property, String status);
    List<Lease> findByEndDateBeforeAndStatus(LocalDate date, String status);
}
