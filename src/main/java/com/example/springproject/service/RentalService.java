package com.example.springproject.service;

import com.example.springproject.model.Customer;
import com.example.springproject.model.Rental;
import com.example.springproject.model.Vehicle;
import com.example.springproject.repository.CustomerRepository;
import com.example.springproject.repository.RentalRepository;
import com.example.springproject.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

@Service
public class RentalService {

    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;
    private final CustomerRepository customerRepository;

    public RentalService(RentalRepository rentalRepository,
                         VehicleRepository vehicleRepository,
                         CustomerRepository customerRepository) {
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
        this.customerRepository = customerRepository;
    }

    public List<Rental> getAll() {
        return rentalRepository.findAll();
    }

    public Rental getById(Long id) {
        return rentalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Rental not found"));
    }

    public List<Rental> getForCustomerUser(Long userId) {
        return rentalRepository.findAll().stream()
                .filter(r -> r.getCustomer() != null
                        && r.getCustomer().getUser() != null
                        && userId.equals(r.getCustomer().getUser().getId()))
                .toList();
    }

    public List<Rental> getByCustomerEmail(String email) {
        if (email == null) return List.of();
        String normalized = email.toLowerCase(Locale.ROOT);
        return rentalRepository.findAll().stream()
                .filter(r -> r.getCustomer() != null
                        && r.getCustomer().getEmail() != null
                        && normalized.equals(r.getCustomer().getEmail().toLowerCase(Locale.ROOT)))
                .toList();
    }

    @Transactional
    public Rental create(Rental incoming) {
        if (incoming.getVehicle() == null || incoming.getVehicle().getId() == null) {
            throw new IllegalArgumentException("Vehicle is required");
        }
        if (incoming.getCustomer() == null || incoming.getCustomer().getId() == null) {
            throw new IllegalArgumentException("Customer is required");
        }
        if (incoming.getRentalDate() == null || incoming.getReturnDate() == null) {
            throw new IllegalArgumentException("Rental and return dates are required");
        }
        if (incoming.getReturnDate().isBefore(incoming.getRentalDate())) {
            throw new IllegalArgumentException("Return date must be on or after rental date");
        }

        Vehicle vehicle = vehicleRepository.findById(incoming.getVehicle().getId())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));
        Customer customer = customerRepository.findById(incoming.getCustomer().getId())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        String status = vehicle.getStatus() != null ? vehicle.getStatus().toUpperCase(Locale.ROOT) : "";
        if ("MAINTENANCE".equals(status) || "OUT OF SERVICE".equals(status)) {
            throw new IllegalStateException("Vehicle is not available for rental (status: " + vehicle.getStatus() + ")");
        }

        long overlaps = rentalRepository.countOverlapping(
                vehicle.getId(), incoming.getRentalDate(), incoming.getReturnDate(), null);
        if (overlaps > 0) {
            throw new IllegalStateException("Vehicle already has a rental overlapping those dates");
        }

        long days = ChronoUnit.DAYS.between(incoming.getRentalDate(), incoming.getReturnDate());
        if (days < 1) days = 1;

        BigDecimal dailyRate = incoming.getDailyRate() != null ? incoming.getDailyRate() : vehicle.getDailyRate();
        BigDecimal total = dailyRate.multiply(BigDecimal.valueOf(days));

        Rental rental = new Rental();
        rental.setVehicle(vehicle);
        rental.setCustomer(customer);
        rental.setRentalDate(incoming.getRentalDate());
        rental.setReturnDate(incoming.getReturnDate());
        rental.setDailyRate(dailyRate);
        rental.setTotalDays((int) days);
        rental.setTotalAmount(total);
        rental.setSecurityDeposit(incoming.getSecurityDeposit() != null
                ? incoming.getSecurityDeposit()
                : dailyRate.multiply(BigDecimal.valueOf(2)));
        rental.setStatus(incoming.getStatus() != null ? incoming.getStatus() : "Active");
        rental.setPickupLocation(incoming.getPickupLocation());
        rental.setDropoffLocation(incoming.getDropoffLocation());
        rental.setInitialMileage(incoming.getInitialMileage() != null
                ? incoming.getInitialMileage()
                : vehicle.getMileage());
        rental.setNotes(incoming.getNotes());

        Rental saved = rentalRepository.save(rental);

        vehicle.setStatus("Rented");
        vehicleRepository.save(vehicle);

        return saved;
    }

    @Transactional
    public Rental update(Long id, Rental incoming) {
        Rental existing = getById(id);
        if (incoming.getReturnDate() != null) {
            existing.setReturnDate(incoming.getReturnDate());
        }
        if (incoming.getStatus() != null) {
            String newStatus = incoming.getStatus();
            existing.setStatus(newStatus);
            if ("Cancelled".equalsIgnoreCase(newStatus) || "Completed".equalsIgnoreCase(newStatus)) {
                Vehicle vehicle = existing.getVehicle();
                if (vehicle != null) {
                    vehicle.setStatus("Available");
                    vehicleRepository.save(vehicle);
                }
            }
        }
        if (incoming.getNotes() != null) existing.setNotes(incoming.getNotes());
        if (incoming.getPickupLocation() != null) existing.setPickupLocation(incoming.getPickupLocation());
        if (incoming.getDropoffLocation() != null) existing.setDropoffLocation(incoming.getDropoffLocation());
        if (incoming.getActualReturnDate() != null) existing.setActualReturnDate(incoming.getActualReturnDate());
        if (incoming.getReturnMileage() != null) existing.setReturnMileage(incoming.getReturnMileage());

        if (existing.getRentalDate() != null && existing.getReturnDate() != null) {
            long days = ChronoUnit.DAYS.between(existing.getRentalDate(), existing.getReturnDate());
            if (days < 1) days = 1;
            existing.setTotalDays((int) days);
            if (existing.getDailyRate() != null) {
                existing.setTotalAmount(existing.getDailyRate().multiply(BigDecimal.valueOf(days)));
            }
        }

        return rentalRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Rental rental = getById(id);
        if ("Active".equalsIgnoreCase(rental.getStatus()) && rental.getVehicle() != null) {
            Vehicle vehicle = rental.getVehicle();
            vehicle.setStatus("Available");
            vehicleRepository.save(vehicle);
        }
        rentalRepository.deleteById(id);
    }

    public boolean isOverdue(Rental rental) {
        return "Active".equalsIgnoreCase(rental.getStatus())
                && rental.getReturnDate() != null
                && rental.getReturnDate().isBefore(LocalDate.now());
    }
}
