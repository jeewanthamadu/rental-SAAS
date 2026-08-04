package com.example.springproject.repository;

import com.example.springproject.model.Owner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OwnerRepository extends JpaRepository<Owner, Long> {
    List<Owner> findByActiveTrueOrderByDisplayOrderAsc();
}
