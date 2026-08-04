package com.example.springproject.repository;

import com.example.springproject.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByStatus(String status);
    List<Vehicle> findByVehicleType(String vehicleType);
    List<Vehicle> findByBrand(String brand);
    List<Vehicle> findByLocation(String location);
}
