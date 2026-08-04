package com.example.springproject.controller;

import com.example.springproject.model.*;
import com.example.springproject.repository.*;
import com.example.springproject.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class DashboardController {

    private static final Logger logger = LoggerFactory.getLogger(DashboardController.class);

    private final VehicleRepository vehicleRepository;
    private final CustomerRepository customerRepository;
    private final RentalRepository rentalRepository;
    private final VehicleReturnRepository vehicleReturnRepository;
    private final PaymentRepository paymentRepository;
    private final BookingRequestRepository bookingRequestRepository;
    private final VehicleMaintenanceRepository vehicleMaintenanceRepository;
    private final AuditLogRepository auditLogRepository;
    private final NotificationService notificationService;

    public DashboardController(VehicleRepository vehicleRepository,
                               CustomerRepository customerRepository,
                               RentalRepository rentalRepository,
                               VehicleReturnRepository vehicleReturnRepository,
                               PaymentRepository paymentRepository,
                               BookingRequestRepository bookingRequestRepository,
                               VehicleMaintenanceRepository vehicleMaintenanceRepository,
                               AuditLogRepository auditLogRepository,
                               NotificationService notificationService) {
        this.vehicleRepository = vehicleRepository;
        this.customerRepository = customerRepository;
        this.rentalRepository = rentalRepository;
        this.vehicleReturnRepository = vehicleReturnRepository;
        this.paymentRepository = paymentRepository;
        this.bookingRequestRepository = bookingRequestRepository;
        this.vehicleMaintenanceRepository = vehicleMaintenanceRepository;
        this.auditLogRepository = auditLogRepository;
        this.notificationService = notificationService;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        logger.info("GET /api/dashboard/stats");
        try {
            AppSettings settings = notificationService.settings();
            LocalDate today = LocalDate.now();
            LocalDate startOfMonth = today.withDayOfMonth(1);
            LocalDate endOfMonth = today.withDayOfMonth(today.lengthOfMonth());

            List<Vehicle> allVehicles = vehicleRepository.findAll();
            List<Customer> allCustomers = customerRepository.findAll();
            List<Rental> allRentals = rentalRepository.findAll();
            List<VehicleReturn> allReturns = vehicleReturnRepository.findAll();
            List<Payment> allPayments = paymentRepository.findAll();
            List<BookingRequest> allBookings = bookingRequestRepository.findAll();
            List<VehicleMaintenance> allMaintenance = vehicleMaintenanceRepository.findAll();

            long totalVehicles = allVehicles.size();
            long availableVehicles = countByStatus(allVehicles.stream().map(Vehicle::getStatus).toList(), "Available");
            long rentedVehicles = countByStatus(allVehicles.stream().map(Vehicle::getStatus).toList(), "Rented");
            long maintenanceVehicles = countByStatus(allVehicles.stream().map(Vehicle::getStatus).toList(), "Maintenance");
            long outOfServiceVehicles = countByStatus(allVehicles.stream().map(Vehicle::getStatus).toList(), "Out of Service")
                    + countByStatus(allVehicles.stream().map(Vehicle::getStatus).toList(), "Out_Of_Service");

            long totalCustomers = allCustomers.size();
            long activeCustomers = allCustomers.stream()
                    .filter(c -> c.getStatus() != null && c.getStatus().equalsIgnoreCase("Active"))
                    .count();

            long totalRentals = allRentals.size();
            long activeRentals = allRentals.stream()
                    .filter(r -> r.getStatus() != null && r.getStatus().equalsIgnoreCase("Active"))
                    .count();
            long completedRentals = allRentals.stream()
                    .filter(r -> r.getStatus() != null && r.getStatus().equalsIgnoreCase("Completed"))
                    .count();
            long reservedRentals = allRentals.stream()
                    .filter(r -> r.getStatus() != null && r.getStatus().equalsIgnoreCase("Reserved"))
                    .count();
            long overdueRentals = allRentals.stream()
                    .filter(r -> isOverdue(r, today))
                    .count();

            BigDecimal totalRevenue = sumAmounts(allRentals.stream()
                    .map(Rental::getTotalAmount)
                    .filter(Objects::nonNull)
                    .toList());
            BigDecimal monthlyRevenue = allRentals.stream()
                    .filter(r -> r.getRentalDate() != null
                            && !r.getRentalDate().isBefore(startOfMonth)
                            && !r.getRentalDate().isAfter(endOfMonth)
                            && r.getTotalAmount() != null)
                    .map(Rental::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            long totalReturns = allReturns.size();
            long pendingReturns = allReturns.stream()
                    .filter(r -> r.getStatus() != null && r.getStatus().equalsIgnoreCase("Pending"))
                    .count();
            long completedReturns = allReturns.stream()
                    .filter(r -> r.getStatus() != null && r.getStatus().equalsIgnoreCase("Completed"))
                    .count();

            long pendingBookings = allBookings.stream()
                    .filter(b -> b.getStatus() != null && b.getStatus().equalsIgnoreCase("Pending"))
                    .count();
            long approvedBookings = allBookings.stream()
                    .filter(b -> b.getStatus() != null && b.getStatus().equalsIgnoreCase("Approved"))
                    .count();
            long rejectedBookings = allBookings.stream()
                    .filter(b -> b.getStatus() != null && b.getStatus().equalsIgnoreCase("Rejected"))
                    .count();

            List<Payment> pendingPaymentList = allPayments.stream()
                    .filter(p -> p.getStatus() != null && p.getStatus().equalsIgnoreCase("Pending"))
                    .toList();
            long pendingPayments = pendingPaymentList.size();
            BigDecimal pendingPaymentAmount = pendingPaymentList.stream()
                    .map(p -> p.getAmount() != null ? p.getAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            long completedPayments = allPayments.stream()
                    .filter(p -> p.getStatus() != null && p.getStatus().equalsIgnoreCase("Completed"))
                    .count();
            BigDecimal collectedThisMonth = allPayments.stream()
                    .filter(p -> p.getStatus() != null && p.getStatus().equalsIgnoreCase("Completed")
                            && p.getPaymentDate() != null
                            && !p.getPaymentDate().isBefore(startOfMonth)
                            && !p.getPaymentDate().isAfter(endOfMonth)
                            && p.getAmount() != null)
                    .map(Payment::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            long openMaintenance = allMaintenance.stream()
                    .filter(m -> m.getStatus() != null
                            && !m.getStatus().equalsIgnoreCase("Completed")
                            && !m.getStatus().equalsIgnoreCase("Cancelled"))
                    .count();

            double utilization = totalVehicles == 0 ? 0
                    : BigDecimal.valueOf(rentedVehicles * 100.0 / totalVehicles)
                    .setScale(0, RoundingMode.HALF_UP).doubleValue();

            List<Map<String, Object>> activeTrips = allRentals.stream()
                    .filter(r -> r.getStatus() != null && r.getStatus().equalsIgnoreCase("Active"))
                    .sorted(Comparator.comparing(r -> r.getReturnDate() != null ? r.getReturnDate() : LocalDate.MAX))
                    .limit(5)
                    .map(r -> toTripSummary(r, today))
                    .collect(Collectors.toList());

            List<Map<String, Object>> pendingBookingItems = allBookings.stream()
                    .filter(b -> b.getStatus() != null && b.getStatus().equalsIgnoreCase("Pending"))
                    .sorted(Comparator.comparing(BookingRequest::getId).reversed())
                    .limit(5)
                    .map(this::toBookingSummary)
                    .collect(Collectors.toList());

            List<Map<String, Object>> recentActivity = auditLogRepository.findTop100ByOrderByCreatedAtDesc()
                    .stream()
                    .limit(6)
                    .map(this::toAuditSummary)
                    .collect(Collectors.toList());

            long openTasks = pendingBookings + overdueRentals + pendingReturns + openMaintenance + pendingPayments;

            Map<String, Object> company = new HashMap<>();
            company.put("name", settings.getCompanyName());
            company.put("currency", settings.getCurrency() != null ? settings.getCurrency() : "USD");
            company.put("supportEmail", settings.getSupportEmail());
            company.put("supportPhone", settings.getSupportPhone());

            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("company", company);
            stats.put("generatedAt", java.time.Instant.now().toString());
            stats.put("openTasks", openTasks);
            stats.put("utilization", utilization);

            stats.put("vehicles", Map.of(
                    "total", totalVehicles,
                    "available", availableVehicles,
                    "rented", rentedVehicles,
                    "maintenance", maintenanceVehicles,
                    "outOfService", outOfServiceVehicles
            ));
            stats.put("customers", Map.of(
                    "total", totalCustomers,
                    "active", activeCustomers
            ));
            stats.put("rentals", Map.of(
                    "total", totalRentals,
                    "active", activeRentals,
                    "completed", completedRentals,
                    "reserved", reservedRentals,
                    "overdue", overdueRentals
            ));
            stats.put("revenue", Map.of(
                    "total", totalRevenue,
                    "monthly", monthlyRevenue,
                    "collectedThisMonth", collectedThisMonth
            ));
            stats.put("returns", Map.of(
                    "total", totalReturns,
                    "pending", pendingReturns,
                    "completed", completedReturns
            ));
            stats.put("bookings", Map.of(
                    "total", allBookings.size(),
                    "pending", pendingBookings,
                    "approved", approvedBookings,
                    "rejected", rejectedBookings
            ));
            stats.put("payments", Map.of(
                    "total", allPayments.size(),
                    "pending", pendingPayments,
                    "pendingAmount", pendingPaymentAmount,
                    "completed", completedPayments
            ));
            stats.put("maintenance", Map.of(
                    "open", openMaintenance,
                    "total", allMaintenance.size()
            ));
            stats.put("activeTrips", activeTrips);
            stats.put("pendingBookings", pendingBookingItems);
            stats.put("recentActivity", recentActivity);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", stats);
            response.put("timestamp", java.time.Instant.now().toString());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error calculating dashboard stats", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            errorResponse.put("timestamp", java.time.Instant.now().toString());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    private static long countByStatus(List<String> statuses, String target) {
        return statuses.stream()
                .filter(s -> s != null && s.equalsIgnoreCase(target))
                .count();
    }

    private static BigDecimal sumAmounts(List<BigDecimal> amounts) {
        return amounts.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static boolean isOverdue(Rental r, LocalDate today) {
        if (r.getStatus() != null && r.getStatus().equalsIgnoreCase("Overdue")) {
            return true;
        }
        return r.getStatus() != null
                && r.getStatus().equalsIgnoreCase("Active")
                && r.getReturnDate() != null
                && r.getReturnDate().isBefore(today);
    }

    private Map<String, Object> toTripSummary(Rental r, LocalDate today) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", r.getId());
        m.put("status", r.getStatus());
        m.put("startDate", r.getRentalDate());
        m.put("endDate", r.getReturnDate());
        m.put("totalAmount", r.getTotalAmount());
        long daysLeft = r.getReturnDate() != null
                ? ChronoUnit.DAYS.between(today, r.getReturnDate())
                : 0;
        m.put("daysUntilReturn", daysLeft);
        m.put("overdue", daysLeft < 0);

        if (r.getVehicle() != null) {
            Map<String, Object> v = new LinkedHashMap<>();
            v.put("id", r.getVehicle().getId());
            v.put("name", r.getVehicle().getName());
            v.put("brand", r.getVehicle().getBrand());
            v.put("model", r.getVehicle().getModel());
            m.put("vehicle", v);
        }
        if (r.getCustomer() != null) {
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("id", r.getCustomer().getId());
            c.put("firstName", r.getCustomer().getFirstName());
            c.put("lastName", r.getCustomer().getLastName());
            c.put("email", r.getCustomer().getEmail());
            m.put("customer", c);
        }
        return m;
    }

    private Map<String, Object> toBookingSummary(BookingRequest b) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", b.getId());
        m.put("status", b.getStatus());
        m.put("startDate", b.getStartDate());
        m.put("endDate", b.getEndDate());
        m.put("estimatedTotal", b.getEstimatedTotal());
        if (b.getVehicle() != null) {
            Map<String, Object> v = new LinkedHashMap<>();
            v.put("id", b.getVehicle().getId());
            v.put("name", b.getVehicle().getName());
            v.put("brand", b.getVehicle().getBrand());
            v.put("model", b.getVehicle().getModel());
            m.put("vehicle", v);
        }
        if (b.getCustomer() != null) {
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("id", b.getCustomer().getId());
            c.put("firstName", b.getCustomer().getFirstName());
            c.put("lastName", b.getCustomer().getLastName());
            c.put("email", b.getCustomer().getEmail());
            m.put("customer", c);
        }
        return m;
    }

    private Map<String, Object> toAuditSummary(AuditLog a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", a.getId());
        m.put("action", a.getAction());
        m.put("username", a.getUsername());
        m.put("entityType", a.getEntityType());
        m.put("entityId", a.getEntityId());
        m.put("details", a.getDetails());
        m.put("createdAt", a.getCreatedAt());
        return m;
    }

    @GetMapping("/debug/vehicles")
    public ResponseEntity<Map<String, Object>> debugVehicles() {
        try {
            List<Vehicle> allVehicles = vehicleRepository.findAll();
            List<Map<String, Object>> vehicleDetails = allVehicles.stream()
                    .map(v -> {
                        Map<String, Object> details = new HashMap<>();
                        details.put("id", v.getId());
                        details.put("name", v.getName());
                        details.put("brand", v.getBrand());
                        details.put("model", v.getModel());
                        details.put("status", v.getStatus());
                        details.put("dailyRate", v.getDailyRate());
                        return details;
                    })
                    .toList();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("totalCount", allVehicles.size());
            response.put("vehicles", vehicleDetails);
            response.put("timestamp", java.time.Instant.now().toString());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}
