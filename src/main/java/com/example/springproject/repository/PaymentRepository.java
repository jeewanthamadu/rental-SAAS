package com.example.springproject.repository;

import com.example.springproject.model.Rental;
import com.example.springproject.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByRental(Rental rental);
    List<Payment> findByStatus(String status);
    List<Payment> findByPaymentDateBetween(LocalDate startDate, LocalDate endDate);
    List<Payment> findByRentalAndStatus(Rental rental, String status);
}
