package com.example.springproject.controller;

import com.example.springproject.model.Owner;
import com.example.springproject.repository.OwnerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/owners")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class OwnerController {
    
    private final OwnerRepository ownerRepository;
    
    @Autowired
    public OwnerController(OwnerRepository ownerRepository) {
        this.ownerRepository = ownerRepository;
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllOwners() {
        List<Owner> owners = ownerRepository.findByActiveTrueOrderByDisplayOrderAsc();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", owners);
        return ResponseEntity.ok(response);
    }
}
