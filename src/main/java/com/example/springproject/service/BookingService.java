package com.example.springproject.service;

import com.example.springproject.model.*;
import com.example.springproject.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

@Service
public class BookingService {

    private final BookingRequestRepository bookingRequestRepository;
    private final VehicleRepository vehicleRepository;
    private final CustomerRepository customerRepository;
    private final RentalRepository rentalRepository;
    private final RentalService rentalService;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final AppSettingsRepository appSettingsRepository;

    public BookingService(BookingRequestRepository bookingRequestRepository,
                          VehicleRepository vehicleRepository,
                          CustomerRepository customerRepository,
                          RentalRepository rentalRepository,
                          RentalService rentalService,
                          NotificationService notificationService,
                          AuditService auditService,
                          AppSettingsRepository appSettingsRepository) {
        this.bookingRequestRepository = bookingRequestRepository;
        this.vehicleRepository = vehicleRepository;
        this.customerRepository = customerRepository;
        this.rentalRepository = rentalRepository;
        this.rentalService = rentalService;
        this.notificationService = notificationService;
        this.auditService = auditService;
        this.appSettingsRepository = appSettingsRepository;
    }

    public List<BookingRequest> all() {
        return bookingRequestRepository.findAll();
    }

    public List<BookingRequest> forCustomer(Long customerId) {
        return bookingRequestRepository.findByCustomerId(customerId);
    }

    public boolean isVehicleAvailable(Long vehicleId, LocalDate start, LocalDate end) {
        if (start == null || end == null || end.isBefore(start)) return false;
        Vehicle vehicle = vehicleRepository.findById(vehicleId).orElse(null);
        if (vehicle == null) return false;
        String status = vehicle.getStatus() != null ? vehicle.getStatus().toUpperCase(Locale.ROOT) : "";
        if ("MAINTENANCE".equals(status) || "OUT OF SERVICE".equals(status)) return false;
        return rentalRepository.countOverlapping(vehicleId, start, end, null) == 0;
    }

    @Transactional
    public BookingRequest create(BookingRequest incoming) {
        Vehicle vehicle = vehicleRepository.findById(incoming.getVehicle().getId())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));
        Customer customer = customerRepository.findById(incoming.getCustomer().getId())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        if (!isVehicleAvailable(vehicle.getId(), incoming.getStartDate(), incoming.getEndDate())) {
            throw new IllegalStateException("Vehicle is not available for the selected dates");
        }

        long days = ChronoUnit.DAYS.between(incoming.getStartDate(), incoming.getEndDate());
        if (days < 1) days = 1;
        BigDecimal total = vehicle.getDailyRate().multiply(BigDecimal.valueOf(days));

        BookingRequest req = new BookingRequest();
        req.setVehicle(vehicle);
        req.setCustomer(customer);
        req.setStartDate(incoming.getStartDate());
        req.setEndDate(incoming.getEndDate());
        req.setEstimatedTotal(total);
        req.setStatus("Pending");
        req.setPickupLocation(incoming.getPickupLocation() != null ? incoming.getPickupLocation() : vehicle.getLocation());
        req.setDropoffLocation(incoming.getDropoffLocation() != null ? incoming.getDropoffLocation() : vehicle.getLocation());
        req.setNotes(incoming.getNotes());

        BookingRequest saved = bookingRequestRepository.save(req);
        auditService.log("BOOKING_CREATED", "BookingRequest", saved.getId(),
                "Vehicle " + vehicle.getId() + " for customer " + customer.getId());
        notificationService.notify(
                customer.getEmail(),
                "Booking request received",
                "Your booking request #" + saved.getId() + " for " + vehicle.getName()
                        + " (" + saved.getStartDate() + " → " + saved.getEndDate() + ") is pending approval."
        );
        AppSettings settings = notificationService.settings();
        notificationService.notify(
                settings.getSupportEmail(),
                "New booking request #" + saved.getId(),
                customer.getFirstName() + " requested " + vehicle.getName()
        );
        return saved;
    }

    @Transactional
    public BookingRequest approve(Long id, String adminNotes) {
        BookingRequest req = bookingRequestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if (!"Pending".equalsIgnoreCase(req.getStatus())) {
            throw new IllegalStateException("Only pending bookings can be approved");
        }
        if (!isVehicleAvailable(req.getVehicle().getId(), req.getStartDate(), req.getEndDate())) {
            throw new IllegalStateException("Vehicle is no longer available for those dates");
        }

        Rental rental = new Rental();
        rental.setVehicle(req.getVehicle());
        rental.setCustomer(req.getCustomer());
        rental.setRentalDate(req.getStartDate());
        rental.setReturnDate(req.getEndDate());
        rental.setDailyRate(req.getVehicle().getDailyRate());
        rental.setPickupLocation(req.getPickupLocation());
        rental.setDropoffLocation(req.getDropoffLocation());
        rental.setNotes(req.getNotes());
        rental.setStatus("Active");

        AppSettings settings = notificationService.settings();
        BigDecimal depositDays = settings.getDefaultDepositDays() != null
                ? settings.getDefaultDepositDays() : BigDecimal.valueOf(2);
        rental.setSecurityDeposit(req.getVehicle().getDailyRate().multiply(depositDays));

        Rental savedRental = rentalService.create(rental);

        req.setStatus("Approved");
        req.setAdminNotes(adminNotes);
        req.setRentalId(savedRental.getId());
        BookingRequest saved = bookingRequestRepository.save(req);

        auditService.log("BOOKING_APPROVED", "BookingRequest", id, "Created rental " + savedRental.getId());
        notificationService.notify(
                req.getCustomer().getEmail(),
                "Booking approved #" + id,
                "Your rental is confirmed. Rental ID: " + savedRental.getId()
                        + ". Please review the rental agreement before pickup."
        );
        return saved;
    }

    @Transactional
    public BookingRequest reject(Long id, String adminNotes) {
        BookingRequest req = bookingRequestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if (!"Pending".equalsIgnoreCase(req.getStatus())) {
            throw new IllegalStateException("Only pending bookings can be rejected");
        }
        req.setStatus("Rejected");
        req.setAdminNotes(adminNotes);
        BookingRequest saved = bookingRequestRepository.save(req);
        auditService.log("BOOKING_REJECTED", "BookingRequest", id, adminNotes);
        notificationService.notify(
                req.getCustomer().getEmail(),
                "Booking declined #" + id,
                adminNotes != null ? adminNotes : "Your booking request was declined."
        );
        return saved;
    }
}
