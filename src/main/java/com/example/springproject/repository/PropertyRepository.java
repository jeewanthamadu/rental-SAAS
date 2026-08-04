package com.example.springproject.repository;

import com.example.springproject.model.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {
    List<Property> findByStatus(String status);
    List<Property> findByPropertyType(String propertyType);
    List<Property> findByCity(String city);
}
