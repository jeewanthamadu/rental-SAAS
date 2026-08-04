package com.example.springproject.repository;

import com.example.springproject.model.BookingRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRequestRepository extends JpaRepository<BookingRequest, Long> {
    List<BookingRequest> findByStatus(String status);
    List<BookingRequest> findByCustomerId(Long customerId);
}
