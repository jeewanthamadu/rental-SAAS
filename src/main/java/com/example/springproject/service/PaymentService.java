package com.example.springproject.service;

import com.example.springproject.model.Rental;
import com.example.springproject.model.Payment;
import com.example.springproject.repository.RentalRepository;
import com.example.springproject.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final RentalRepository rentalRepository;
    
    @Autowired
    public PaymentService(PaymentRepository paymentRepository, RentalRepository rentalRepository) {
        this.paymentRepository = paymentRepository;
        this.rentalRepository = rentalRepository;
    }
    
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }
    
    public Optional<Payment> getPaymentById(Long id) {
        return paymentRepository.findById(id);
    }
    
    public List<Payment> getPaymentsByRental(Long rentalId) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("Rental not found"));
        return paymentRepository.findByRental(rental);
    }
    
    public List<Payment> getPaymentsByStatus(String status) {
        return paymentRepository.findByStatus(status);
    }
    
    public List<Payment> getPaymentsByDateRange(LocalDate startDate, LocalDate endDate) {
        return paymentRepository.findByPaymentDateBetween(startDate, endDate);
    }
    
    public Payment createPayment(Payment payment) {
        if (!rentalRepository.existsById(payment.getRental().getId())) {
            throw new IllegalArgumentException("Rental not found");
        }
        return paymentRepository.save(payment);
    }
    
    public Payment updatePayment(Long id, Payment payment) {
        return paymentRepository.findById(id)
                .map(existing -> {
                    existing.setRental(payment.getRental());
                    existing.setPaymentDate(payment.getPaymentDate());
                    existing.setAmount(payment.getAmount());
                    existing.setPaymentMethod(payment.getPaymentMethod());
                    existing.setStatus(payment.getStatus());
                    existing.setReferenceNumber(payment.getReferenceNumber());
                    existing.setDueDate(payment.getDueDate());
                    existing.setNotes(payment.getNotes());
                    existing.setTransactionId(payment.getTransactionId());
                    existing.setLateFee(payment.getLateFee());
                    existing.setPaymentType(payment.getPaymentType());
                    return paymentRepository.save(existing);
                })
                .orElseThrow(() -> new IllegalArgumentException("Payment not found with id: " + id));
    }
    
    public void deletePayment(Long id) {
        if (!paymentRepository.existsById(id)) {
            throw new IllegalArgumentException("Payment not found with id: " + id);
        }
        paymentRepository.deleteById(id);
    }
}
