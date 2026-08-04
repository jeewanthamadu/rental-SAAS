package com.example.springproject.controller;

import com.example.springproject.model.Payment;
import com.example.springproject.model.Rental;
import com.example.springproject.model.Vehicle;
import com.example.springproject.repository.PaymentRepository;
import com.example.springproject.repository.RentalRepository;
import com.example.springproject.repository.VehicleRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class ReportsController {

    private final RentalRepository rentalRepository;
    private final PaymentRepository paymentRepository;
    private final VehicleRepository vehicleRepository;

    public ReportsController(RentalRepository rentalRepository,
                             PaymentRepository paymentRepository,
                             VehicleRepository vehicleRepository) {
        this.rentalRepository = rentalRepository;
        this.paymentRepository = paymentRepository;
        this.vehicleRepository = vehicleRepository;
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> summary(@RequestParam(defaultValue = "month") String range) {
        LocalDate[] window = resolveRange(range);
        LocalDate start = window[0];
        LocalDate end = window[1];

        List<Rental> rentals = rentalRepository.findAll().stream()
                .filter(r -> r.getRentalDate() != null
                        && !r.getRentalDate().isBefore(start)
                        && !r.getRentalDate().isAfter(end))
                .toList();

        List<Payment> payments = paymentRepository.findAll().stream()
                .filter(p -> p.getPaymentDate() != null
                        && !p.getPaymentDate().isBefore(start)
                        && !p.getPaymentDate().isAfter(end)
                        && "Completed".equalsIgnoreCase(p.getStatus()))
                .toList();

        BigDecimal rentalRevenue = rentals.stream()
                .map(r -> r.getTotalAmount() != null ? r.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal paymentRevenue = payments.stream()
                .map(p -> p.getAmount() != null ? p.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long overdue = rentalRepository.findAll().stream()
                .filter(r -> "Active".equalsIgnoreCase(r.getStatus())
                        && r.getReturnDate() != null
                        && r.getReturnDate().isBefore(LocalDate.now()))
                .count();

        List<Vehicle> vehicles = vehicleRepository.findAll();
        long rented = vehicles.stream()
                .filter(v -> v.getStatus() != null && v.getStatus().equalsIgnoreCase("Rented"))
                .count();
        double utilization = vehicles.isEmpty() ? 0
                : (rented * 100.0) / vehicles.size();

        Map<String, Object> fleet = new HashMap<>();
        fleet.put("total", vehicles.size());
        fleet.put("rented", rented);
        fleet.put("available", vehicles.stream()
                .filter(v -> "Available".equalsIgnoreCase(v.getStatus())).count());
        fleet.put("maintenance", vehicles.stream()
                .filter(v -> "Maintenance".equalsIgnoreCase(v.getStatus())).count());
        fleet.put("utilizationRate", BigDecimal.valueOf(utilization).setScale(1, RoundingMode.HALF_UP));

        Map<String, Object> data = new HashMap<>();
        data.put("range", range);
        data.put("startDate", start.toString());
        data.put("endDate", end.toString());
        data.put("totalRentals", rentals.size());
        data.put("activeRentals", rentals.stream().filter(r -> "Active".equalsIgnoreCase(r.getStatus())).count());
        data.put("completedRentals", rentals.stream().filter(r -> "Completed".equalsIgnoreCase(r.getStatus())).count());
        data.put("overdueRentals", overdue);
        data.put("rentalRevenue", rentalRevenue);
        data.put("paymentRevenue", paymentRevenue);
        data.put("totalRevenue", paymentRevenue.compareTo(BigDecimal.ZERO) > 0 ? paymentRevenue : rentalRevenue);
        data.put("fleet", fleet);
        data.put("paymentsByType", payments.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getPaymentType() != null ? p.getPaymentType() : "Other",
                        Collectors.reducing(BigDecimal.ZERO, Payment::getAmount, BigDecimal::add)
                )));

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", data);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/export.csv")
    public ResponseEntity<byte[]> exportCsv(@RequestParam(defaultValue = "month") String range) {
        LocalDate[] window = resolveRange(range);
        StringBuilder sb = new StringBuilder("id,customer,vehicle,start,end,status,total\n");
        rentalRepository.findAll().stream()
                .filter(r -> r.getRentalDate() != null
                        && !r.getRentalDate().isBefore(window[0])
                        && !r.getRentalDate().isAfter(window[1]))
                .forEach(r -> sb.append(r.getId()).append(',')
                        .append(safe(r.getCustomer() != null
                                ? r.getCustomer().getFirstName() + " " + r.getCustomer().getLastName() : ""))
                        .append(',')
                        .append(safe(r.getVehicle() != null ? r.getVehicle().getName() : ""))
                        .append(',')
                        .append(r.getRentalDate()).append(',')
                        .append(r.getReturnDate()).append(',')
                        .append(r.getStatus()).append(',')
                        .append(r.getTotalAmount() != null ? r.getTotalAmount() : 0)
                        .append('\n'));

        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=drivelane-rentals-" + range + ".csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(bytes);
    }

    private LocalDate[] resolveRange(String range) {
        LocalDate end = LocalDate.now();
        LocalDate start = switch (range == null ? "month" : range.toLowerCase(Locale.ROOT)) {
            case "today" -> end;
            case "week" -> end.minusDays(7);
            case "year" -> end.minusYears(1);
            case "all" -> LocalDate.of(2000, 1, 1);
            default -> end.withDayOfMonth(1);
        };
        return new LocalDate[]{start, end};
    }

    private String safe(String value) {
        return "\"" + (value == null ? "" : value.replace("\"", "'")) + "\"";
    }
}
