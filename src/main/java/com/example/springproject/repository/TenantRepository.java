package com.example.springproject.repository;

import com.example.springproject.model.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, Long> {
    Optional<Tenant> findByEmail(String email);
    List<Tenant> findByStatus(String status);
    List<Tenant> findByCity(String city);
}
