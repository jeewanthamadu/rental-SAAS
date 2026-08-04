package com.example.springproject.config;

import com.example.springproject.model.AppSettings;
import com.example.springproject.model.Branch;
import com.example.springproject.model.Customer;
import com.example.springproject.model.User;
import com.example.springproject.repository.AppSettingsRepository;
import com.example.springproject.repository.BranchRepository;
import com.example.springproject.repository.CustomerRepository;
import com.example.springproject.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Order(3)
public class FeatureDataInitializer implements CommandLineRunner {

    private final AppSettingsRepository settingsRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public FeatureDataInitializer(AppSettingsRepository settingsRepository,
                                  BranchRepository branchRepository,
                                  UserRepository userRepository,
                                  CustomerRepository customerRepository,
                                  PasswordEncoder passwordEncoder) {
        this.settingsRepository = settingsRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (settingsRepository.count() == 0) {
            AppSettings settings = new AppSettings();
            settings.setCompanyName("DriveLane");
            settings.setSupportEmail("support@drivelane.app");
            settings.setSupportPhone("+1-555-0100");
            settings.setOnboardingCompleted(false);
            settingsRepository.save(settings);
            System.out.println("✓ App settings initialized");
        }

        if (branchRepository.count() == 0) {
            Branch main = new Branch();
            main.setName("Main Office");
            main.setAddress("100 Fleet Avenue");
            main.setCity("Metro City");
            main.setPhone("+1-555-0100");
            main.setEmail("main@drivelane.app");
            main.setActive(true);
            branchRepository.save(main);

            Branch airport = new Branch();
            airport.setName("Airport Desk");
            airport.setAddress("Terminal 2, Rental Level");
            airport.setCity("Metro City");
            airport.setPhone("+1-555-0101");
            airport.setEmail("airport@drivelane.app");
            airport.setActive(true);
            branchRepository.save(airport);
            System.out.println("✓ Branches initialized");
        }

        if (userRepository.findByUsername("staff").isEmpty()) {
            User staff = new User();
            staff.setUsername("staff");
            staff.setEmail("staff@drivelane.app");
            staff.setPassword(passwordEncoder.encode("staff123"));
            staff.setRole("STAFF");
            staff.setActive(true);
            staff.setFullName("Front Desk Staff");
            userRepository.save(staff);
            System.out.println("✓ Staff user created: staff / staff123");
        }

        userRepository.findByUsername("customer").ifPresent(user -> {
            var linked = customerRepository.findByUserId(user.getId());
            if (linked.isPresent()) return;
            var byEmail = customerRepository.findByEmail(user.getEmail());
            if (byEmail.isPresent()) {
                Customer existing = byEmail.get();
                existing.setUser(user);
                customerRepository.save(existing);
                System.out.println("✓ Linked existing customer profile to user 'customer'");
                return;
            }
            Customer c = new Customer();
            c.setFirstName("Test");
            c.setLastName("Customer");
            c.setEmail(user.getEmail());
            c.setPhone(user.getPhone() != null ? user.getPhone() : "N/A");
            c.setStatus("Active");
            c.setUser(user);
            customerRepository.save(c);
            System.out.println("✓ Created customer profile for user 'customer'");
        });
    }
}
