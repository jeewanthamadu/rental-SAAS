package com.example.springproject.repository;

import com.example.springproject.model.VehicleMaintenance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleMaintenanceRepository extends JpaRepository<VehicleMaintenance, Long> {
    List<VehicleMaintenance> findByStatus(String status);
    List<VehicleMaintenance> findByVehicleId(Long vehicleId);
}
