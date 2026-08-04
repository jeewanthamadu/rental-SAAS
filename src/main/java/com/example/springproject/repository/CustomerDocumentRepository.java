package com.example.springproject.repository;

import com.example.springproject.model.CustomerDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerDocumentRepository extends JpaRepository<CustomerDocument, Long> {
    List<CustomerDocument> findByCustomerId(Long customerId);
    List<CustomerDocument> findByRentalId(Long rentalId);
}
