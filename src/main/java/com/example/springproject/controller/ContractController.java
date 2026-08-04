package com.example.springproject.controller;

import com.example.springproject.model.AppSettings;
import com.example.springproject.model.Rental;
import com.example.springproject.repository.RentalRepository;
import com.example.springproject.service.NotificationService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/contracts")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class ContractController {

    private final RentalRepository rentalRepository;
    private final NotificationService notificationService;

    public ContractController(RentalRepository rentalRepository, NotificationService notificationService) {
        this.rentalRepository = rentalRepository;
        this.notificationService = notificationService;
    }

    @GetMapping("/rental/{id}")
    public ResponseEntity<Map<String, Object>> rentalContract(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Rental not found"));
        AppSettings settings = notificationService.settings();

        String customer = rental.getCustomer() != null
                ? rental.getCustomer().getFirstName() + " " + rental.getCustomer().getLastName()
                : "Customer";
        String vehicle = rental.getVehicle() != null ? rental.getVehicle().getName() : "Vehicle";

        String html = """
                <!DOCTYPE html><html><head><meta charset="utf-8"><title>Rental Agreement #%d</title>
                <style>
                body{font-family:Georgia,serif;max-width:800px;margin:40px auto;color:#102a2e;line-height:1.5}
                h1{font-size:28px;margin-bottom:4px} .muted{color:#5d6f6d}
                .box{border:1px solid #d3dedc;padding:16px;margin:16px 0;border-radius:8px}
                .sign{margin-top:48px;display:flex;gap:40px}.line{border-top:1px solid #102a2e;margin-top:40px;width:240px}
                @media print{body{margin:20px}}
                </style></head><body>
                <h1>%s — Rental Agreement</h1>
                <p class="muted">Agreement #%d · Generated for print / PDF</p>
                <div class="box">
                  <p><strong>Customer:</strong> %s</p>
                  <p><strong>Vehicle:</strong> %s</p>
                  <p><strong>Period:</strong> %s → %s</p>
                  <p><strong>Daily rate:</strong> %s %s</p>
                  <p><strong>Total:</strong> %s %s</p>
                  <p><strong>Security deposit:</strong> %s %s</p>
                  <p><strong>Pickup / Dropoff:</strong> %s / %s</p>
                </div>
                <h3>Terms</h3>
                <p>%s</p>
                <h3>Cancellation</h3>
                <p>%s</p>
                <p>By signing, the renter confirms they hold a valid license and accept liability for damage beyond normal wear.</p>
                <div class="sign">
                  <div><div class="line"></div><div>Customer signature</div></div>
                  <div><div class="line"></div><div>Operator signature</div></div>
                </div>
                <script>window.onload=()=>setTimeout(()=>window.print(),300)</script>
                </body></html>
                """.formatted(
                rental.getId(),
                settings.getCompanyName(),
                rental.getId(),
                customer,
                vehicle,
                rental.getRentalDate(),
                rental.getReturnDate(),
                settings.getCurrency(),
                rental.getDailyRate(),
                settings.getCurrency(),
                rental.getTotalAmount(),
                settings.getCurrency(),
                rental.getSecurityDeposit(),
                rental.getPickupLocation() != null ? rental.getPickupLocation() : "—",
                rental.getDropoffLocation() != null ? rental.getDropoffLocation() : "—",
                settings.getRentalTerms(),
                settings.getCancellationPolicy()
        );

        response.put("success", true);
        response.put("data", Map.of(
                "rentalId", rental.getId(),
                "html", html,
                "title", settings.getCompanyName() + " Agreement #" + rental.getId()
        ));
        return ResponseEntity.ok(response);
    }

    @GetMapping(value = "/rental/{id}/print", produces = MediaType.TEXT_HTML_VALUE)
    public String print(@PathVariable Long id) {
        Map<String, Object> body = rentalContract(id).getBody();
        if (body == null) return "<p>Not found</p>";
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) body.get("data");
        return data != null ? String.valueOf(data.get("html")) : "<p>Not found</p>";
    }
}
