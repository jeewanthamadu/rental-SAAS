package com.example.springproject.repository;

import com.example.springproject.model.Rental;
import com.example.springproject.model.Vehicle;
import com.example.springproject.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {
    List<Rental> findByVehicle(Vehicle vehicle);
    List<Rental> findByCustomer(Customer customer);
    List<Rental> findByStatus(String status);
    List<Rental> findByRentalDateBetween(LocalDate startDate, LocalDate endDate);
    List<Rental> findByReturnDateBeforeAndStatus(LocalDate date, String status);
    Optional<Rental> findByVehicleAndStatus(Vehicle vehicle, String status);

    @Query("""
        SELECT COUNT(r) FROM Rental r
        WHERE r.vehicle.id = :vehicleId
          AND UPPER(r.status) IN ('ACTIVE', 'PENDING', 'RESERVED', 'OVERDUE')
          AND r.rentalDate <= :endDate
          AND r.returnDate >= :startDate
          AND (:excludeId IS NULL OR r.id <> :excludeId)
        """)
    long countOverlapping(
            @Param("vehicleId") Long vehicleId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("excludeId") Long excludeId
    );
}
