package com.example.springproject.service;

import com.example.springproject.model.Property;
import com.example.springproject.repository.PropertyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PropertyService {
    
    private final PropertyRepository propertyRepository;
    
    @Autowired
    public PropertyService(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }
    
    public List<Property> getAllProperties() {
        return propertyRepository.findAll();
    }
    
    public Optional<Property> getPropertyById(Long id) {
        return propertyRepository.findById(id);
    }
    
    public List<Property> getPropertiesByStatus(String status) {
        return propertyRepository.findByStatus(status);
    }
    
    public List<Property> getPropertiesByType(String type) {
        return propertyRepository.findByPropertyType(type);
    }
    
    public Property createProperty(Property property) {
        return propertyRepository.save(property);
    }
    
    public Property updateProperty(Long id, Property property) {
        return propertyRepository.findById(id)
                .map(existing -> {
                    existing.setName(property.getName());
                    existing.setAddress(property.getAddress());
                    existing.setCity(property.getCity());
                    existing.setState(property.getState());
                    existing.setZipCode(property.getZipCode());
                    existing.setPropertyType(property.getPropertyType());
                    existing.setBedrooms(property.getBedrooms());
                    existing.setBathrooms(property.getBathrooms());
                    existing.setSquareFootage(property.getSquareFootage());
                    existing.setMonthlyRent(property.getMonthlyRent());
                    existing.setDescription(property.getDescription());
                    existing.setStatus(property.getStatus());
                    existing.setAmenities(property.getAmenities());
                    existing.setImageUrl(property.getImageUrl());
                    return propertyRepository.save(existing);
                })
                .orElseThrow(() -> new IllegalArgumentException("Property not found with id: " + id));
    }
    
    public void deleteProperty(Long id) {
        if (!propertyRepository.existsById(id)) {
            throw new IllegalArgumentException("Property not found with id: " + id);
        }
        propertyRepository.deleteById(id);
    }
}
