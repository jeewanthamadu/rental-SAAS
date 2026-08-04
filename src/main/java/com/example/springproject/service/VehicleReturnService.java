package com.example.springproject.service;

import com.example.springproject.model.Payment;
import com.example.springproject.model.Rental;
import com.example.springproject.model.Vehicle;
import com.example.springproject.model.VehicleReturn;
import com.example.springproject.repository.PaymentRepository;
import com.example.springproject.repository.RentalRepository;
import com.example.springproject.repository.VehicleRepository;
import com.example.springproject.repository.VehicleReturnRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class VehicleReturnService {

    private final VehicleReturnRepository vehicleReturnRepository;
    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;
    private final PaymentRepository paymentRepository;

    public VehicleReturnService(VehicleReturnRepository vehicleReturnRepository,
                                RentalRepository rentalRepository,
                                VehicleRepository vehicleRepository,
                                PaymentRepository paymentRepository) {
        this.vehicleReturnRepository = vehicleReturnRepository;
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
        this.paymentRepository = paymentRepository;
    }

    public List<VehicleReturn> getAll() {
        return vehicleReturnRepository.findAll();
    }

    public VehicleReturn getById(Long id) {
        return vehicleReturnRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Return not found"));
    }

    @Transactional
    public VehicleReturn processReturn(VehicleReturn incoming) {
        if (incoming.getRental() == null || incoming.getRental().getId() == null) {
            throw new IllegalArgumentException("Rental is required");
        }

        Rental rental = rentalRepository.findById(incoming.getRental().getId())
                .orElseThrow(() -> new IllegalArgumentException("Rental not found"));

        if ("Completed".equalsIgnoreCase(rental.getStatus()) || "Cancelled".equalsIgnoreCase(rental.getStatus())) {
            throw new IllegalStateException("Rental is already " + rental.getStatus());
        }

        if (vehicleReturnRepository.findAll().stream()
                .anyMatch(r -> r.getRental() != null && rental.getId().equals(r.getRental().getId()))) {
            throw new IllegalStateException("A return already exists for this rental");
        }

        LocalDate returnDate = incoming.getReturnDate() != null ? incoming.getReturnDate() : LocalDate.now();
        Integer mileage = incoming.getReturnMileage();
        if (mileage == null) {
            throw new IllegalArgumentException("Return mileage is required");
        }

        VehicleReturn vehicleReturn = new VehicleReturn();
        vehicleReturn.setRental(rental);
        vehicleReturn.setReturnDate(returnDate);
        vehicleReturn.setReturnMileage(mileage);
        vehicleReturn.setCondition(incoming.getCondition() != null ? incoming.getCondition() : "Good");
        vehicleReturn.setDamageDescription(incoming.getDamageDescription());
        vehicleReturn.setDamageCost(incoming.getDamageCost() != null ? incoming.getDamageCost() : BigDecimal.ZERO);
        vehicleReturn.setAdditionalCharges(incoming.getAdditionalCharges() != null
                ? incoming.getAdditionalCharges() : BigDecimal.ZERO);
        vehicleReturn.setReturnLocation(incoming.getReturnLocation());
        vehicleReturn.setNotes(incoming.getNotes());
        vehicleReturn.setStatus(incoming.getStatus() != null ? incoming.getStatus() : "Completed");

        BigDecimal deposit = rental.getSecurityDeposit() != null ? rental.getSecurityDeposit() : BigDecimal.ZERO;
        BigDecimal charges = vehicleReturn.getDamageCost().add(vehicleReturn.getAdditionalCharges());
        BigDecimal refund = deposit.subtract(charges);
        if (refund.compareTo(BigDecimal.ZERO) < 0) {
            refund = BigDecimal.ZERO;
        }
        vehicleReturn.setRefundAmount(incoming.getRefundAmount() != null ? incoming.getRefundAmount() : refund);

        VehicleReturn saved = vehicleReturnRepository.save(vehicleReturn);

        // Sync rental + vehicle status
        rental.setStatus("Completed");
        rental.setActualReturnDate(returnDate);
        rental.setReturnMileage(mileage);
        rentalRepository.save(rental);

        Vehicle vehicle = rental.getVehicle();
        if (vehicle != null) {
            vehicle.setStatus("Available");
            vehicle.setMileage(mileage);
            vehicleRepository.save(vehicle);
        }

        // Record extra charges as payment if any
        if (charges.compareTo(BigDecimal.ZERO) > 0) {
            Payment payment = new Payment();
            payment.setRental(rental);
            payment.setAmount(charges);
            payment.setPaymentDate(returnDate);
            payment.setPaymentMethod("Cash");
            payment.setStatus("Completed");
            payment.setPaymentType("Additional Charges");
            payment.setNotes("Auto-created from vehicle return #" + saved.getId());
            paymentRepository.save(payment);
        }

        return saved;
    }

    @Transactional
    public VehicleReturn update(Long id, VehicleReturn incoming) {
        VehicleReturn existing = getById(id);
        if (incoming.getCondition() != null) existing.setCondition(incoming.getCondition());
        if (incoming.getDamageDescription() != null) existing.setDamageDescription(incoming.getDamageDescription());
        if (incoming.getDamageCost() != null) existing.setDamageCost(incoming.getDamageCost());
        if (incoming.getAdditionalCharges() != null) existing.setAdditionalCharges(incoming.getAdditionalCharges());
        if (incoming.getRefundAmount() != null) existing.setRefundAmount(incoming.getRefundAmount());
        if (incoming.getNotes() != null) existing.setNotes(incoming.getNotes());
        if (incoming.getStatus() != null) existing.setStatus(incoming.getStatus());
        if (incoming.getReturnLocation() != null) existing.setReturnLocation(incoming.getReturnLocation());
        return vehicleReturnRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        vehicleReturnRepository.deleteById(id);
    }
}
