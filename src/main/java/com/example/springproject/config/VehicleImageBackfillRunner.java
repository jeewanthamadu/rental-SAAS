package com.example.springproject.config;

import com.example.springproject.model.Vehicle;
import com.example.springproject.repository.VehicleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Ensures every vehicle has a consistent professional image URL.
 */
@Component
@Order(4)
public class VehicleImageBackfillRunner implements CommandLineRunner {

    private static final Map<String, List<String>> IMAGES = Map.of(
            "SEDAN", List.of(
                    "https://images.unsplash.com/photo-1621007947382-bb3c3994e3fb?auto=format&fit=crop&w=1200&q=80",
                    "https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?auto=format&fit=crop&w=1200&q=80"
            ),
            "SUV", List.of(
                    "https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=1200&q=80",
                    "https://images.unsplash.com/photo-1533473359331-0135ef1bdf37?auto=format&fit=crop&w=1200&q=80"
            ),
            "SPORTS", List.of(
                    "https://images.unsplash.com/photo-1494976388531-d1058494cdd8?auto=format&fit=crop&w=1200&q=80",
                    "https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=1200&q=80"
            ),
            "COMPACT", List.of(
                    "https://images.unsplash.com/photo-1549317661-bd32c8ce0db2?auto=format&fit=crop&w=1200&q=80"
            ),
            "LUXURY", List.of(
                    "https://images.unsplash.com/photo-1563720360172-67b8f3dce741?auto=format&fit=crop&w=1200&q=80"
            ),
            "ELECTRIC", List.of(
                    "https://images.unsplash.com/photo-1560958089-b8a1929cea89?auto=format&fit=crop&w=1200&q=80"
            )
    );

    private static final String FALLBACK =
            "https://images.unsplash.com/photo-1492144534655-ae79c964c9d7?auto=format&fit=crop&w=1200&q=80";

    private final VehicleRepository vehicleRepository;

    public VehicleImageBackfillRunner(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    public void run(String... args) {
        int updated = 0;
        for (Vehicle v : vehicleRepository.findAll()) {
            String current = v.getImageUrl();
            boolean needs =
                    current == null
                            || current.isBlank()
                            || current.contains("placeholder")
                            || !current.startsWith("http")
                            || current.contains("emoji");
            // Also refresh legacy blank stock so every vehicle gets a type-matched photo
            if (!needs && current.startsWith("http")) {
                continue;
            }

            String type = v.getVehicleType() != null
                    ? v.getVehicleType().toUpperCase(Locale.ROOT)
                    : "SEDAN";
            List<String> pool = IMAGES.getOrDefault(type, IMAGES.get("SEDAN"));
            if (pool == null || pool.isEmpty()) {
                v.setImageUrl(FALLBACK);
            } else {
                int idx = (int) (Math.abs(v.getId() != null ? v.getId() : 0) % pool.size());
                v.setImageUrl(pool.get(idx));
            }
            vehicleRepository.save(v);
            updated++;
        }
        if (updated > 0) {
            System.out.println("✓ Vehicle images backfilled: " + updated);
        }
    }
}
