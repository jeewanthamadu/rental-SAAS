package com.example.springproject.repository;

import com.example.springproject.model.Rental;
import com.example.springproject.model.VehicleReturn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleReturnRepository extends JpaRepository<VehicleReturn, Long> {
    Optional<VehicleReturn> findByRental(Rental rental);
    List<VehicleReturn> findByStatus(String status);
}
