package com.example.springproject.config;

import com.example.springproject.model.*;
import com.example.springproject.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@Order(2)
public class VehicleDataInitializer implements CommandLineRunner {
    
    private final VehicleRepository vehicleRepository;
    private final OwnerRepository ownerRepository;
    private final WebsiteContentRepository websiteContentRepository;
    private final UserRepository userRepository;
    private final HomePageContentRepository homePageContentRepository;
    private final TestimonialRepository testimonialRepository;
    private final RentalRepository rentalRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Autowired
    public VehicleDataInitializer(VehicleRepository vehicleRepository,
                                  OwnerRepository ownerRepository,
                                  WebsiteContentRepository websiteContentRepository,
                                  UserRepository userRepository,
                                  HomePageContentRepository homePageContentRepository,
                                  TestimonialRepository testimonialRepository,
                                  RentalRepository rentalRepository,
                                  CustomerRepository customerRepository,
                                  PasswordEncoder passwordEncoder) {
        this.vehicleRepository = vehicleRepository;
        this.ownerRepository = ownerRepository;
        this.websiteContentRepository = websiteContentRepository;
        this.userRepository = userRepository;
        this.homePageContentRepository = homePageContentRepository;
        this.testimonialRepository = testimonialRepository;
        this.rentalRepository = rentalRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Override
    public void run(String... args) throws Exception {
        if (vehicleRepository.count() == 0) {
            initializeVehicles();
            System.out.println("✓ Sample vehicles initialized: " + vehicleRepository.count() + " vehicles");
        }
        
        if (ownerRepository.count() == 0) {
            initializeOwners();
            System.out.println("✓ Owners initialized: " + ownerRepository.count());
        }
        
        if (websiteContentRepository.count() == 0) {
            initializeWebsiteContent();
            System.out.println("✓ Website content initialized: " + websiteContentRepository.count());
        }
        
        if (userRepository.count() == 0) {
            initializeUsers();
            System.out.println("✓ Users initialized: " + userRepository.count());
        } else {
            // Check if admin user exists
            Optional<User> adminOpt = userRepository.findByUsername("admin");
            if (adminOpt.isEmpty()) {
                System.out.println("⚠ Admin user not found, creating...");
                initializeUsers();
            } else {
                System.out.println("ℹ Admin user already exists");
            }
        }
        
        if (homePageContentRepository.count() == 0) {
            initializeHomePageContent();
            System.out.println("✓ Home page content initialized: " + homePageContentRepository.count());
        }
        
        if (testimonialRepository.count() == 0) {
            initializeTestimonials();
            System.out.println("✓ Testimonials initialized: " + testimonialRepository.count());
        }
        
        if (customerRepository.count() == 0) {
            initializeCustomers();
            System.out.println("✓ Customers initialized: " + customerRepository.count());
        }
        
        if (rentalRepository.count() == 0) {
            initializeRentals();
            System.out.println("✓ Sample rental initialized: " + rentalRepository.count());
        }
    }
    
    private void initializeVehicles() {
        // Multiple sample vehicles to demonstrate the system
        Vehicle[] vehicles = {
            // Sedan
            createVehicle("Premium Sedan", "Toyota", "Camry 2024", "TY-2024-001", 2024, "Silver", 
                "Sedan", 5, "Automatic", "Petrol", new BigDecimal("45.00"), 
                "Comfortable and reliable sedan perfect for business or leisure", "Available", 
                "Auto Transmission, Air Conditioning, GPS Navigation, Bluetooth, USB Charging", null, 15000, "Main Office"),
            
            // SUV
            createVehicle("Family SUV", "Honda", "CR-V 2024", "HN-2024-002", 2024, "Black", 
                "SUV", 7, "Automatic", "Hybrid", new BigDecimal("65.00"), 
                "Spacious SUV perfect for family trips with advanced safety features", "Available", 
                "AWD, Leather Seats, Sunroof, 360 Camera, Lane Assist, Adaptive Cruise Control", null, 8500, "Main Office"),
            
            // Sports Car
            createVehicle("Sports Coupe", "Ford", "Mustang 2024", "FD-2024-003", 2024, "Red", 
                "Sports", 4, "Manual", "Petrol", new BigDecimal("85.00"), 
                "Powerful sports car for thrill-seekers and driving enthusiasts", "Available", 
                "V8 Engine, Sport Mode, Premium Sound System, Racing Seats, Performance Brakes", null, 12000, "Main Office"),
            
            // Compact Car
            createVehicle("City Compact", "Mazda", "3 Hatchback 2024", "MZ-2024-004", 2024, "Blue", 
                "Hatchback", 5, "Automatic", "Petrol", new BigDecimal("35.00"), 
                "Fuel-efficient compact car ideal for city driving", "Available", 
                "Apple CarPlay, Android Auto, Parking Sensors, Backup Camera, Eco Mode", null, 18000, "Main Office"),
            
            // Luxury Sedan
            createVehicle("Luxury Executive", "BMW", "5 Series 2024", "BW-2024-005", 2024, "White", 
                "Sedan", 5, "Automatic", "Hybrid", new BigDecimal("95.00"), 
                "Premium luxury sedan with cutting-edge technology", "Rented", 
                "Leather Interior, Massage Seats, Head-up Display, Premium Audio, Driver Assist Plus", null, 5200, "Main Office"),
            
            // Electric Vehicle
            createVehicle("Electric Future", "Tesla", "Model 3 2024", "TS-2024-006", 2024, "Gray", 
                "Sedan", 5, "Automatic", "Electric", new BigDecimal("75.00"), 
                "Zero-emission electric vehicle with autopilot capabilities", "Available", 
                "Autopilot, Full Self-Driving, Premium Connectivity, Glass Roof, Supercharger Access", null, 9800, "Main Office"),
        };
        
        for (Vehicle vehicle : vehicles) {
            vehicleRepository.save(vehicle);
        }
    }
    
    private void initializeOwners() {
        // Only ONE sample owner to demonstrate the system
        Owner[] owners = {
            createOwner("John Anderson", "CEO & Founder", 
                "With over 20 years of experience in the automotive industry, John founded CarRent Pro with a vision to revolutionize vehicle rental services. His passion for customer satisfaction drives our company's success.",
                "john.anderson@carrentpro.com", "+1-555-0101", null, 
                "https://linkedin.com/in/johnanderson", "https://twitter.com/johnanderson", 1),
        };
        
        for (Owner owner : owners) {
            ownerRepository.save(owner);
        }
    }
    
    private void initializeWebsiteContent() {
        WebsiteContent[] contents = {
            createContent("home-hero", "Rent Your Dream Car Today", 
                "Experience luxury and convenience with our premium vehicle rental service. Choose from a wide range of vehicles and hit the road in style.",
                null, "Browse Vehicles", "/vehicles", 1, "hero"),
            
            createContent("home-features-1", "Fast & Easy Booking", 
                "Book your vehicle in minutes with our streamlined online booking system. No hassle, no waiting.",
                null, null, null, 1, "feature"),
            
            createContent("home-features-2", "24/7 Support", 
                "Our dedicated support team is available around the clock to assist you with any questions or concerns.",
                null, null, null, 2, "feature"),
            
            createContent("home-features-3", "Best Prices Guaranteed", 
                "We offer competitive rates without compromising on quality. Find the best deals on premium vehicles.",
                null, null, null, 3, "feature"),
            
            createContent("about-company", "About CarRent Pro", 
                "CarRent Pro has been serving customers since 2010, providing reliable and affordable vehicle rental services. We pride ourselves on maintaining a modern fleet and delivering exceptional customer service.",
                null, null, null, 1, "section"),
        };
        
        for (WebsiteContent content : contents) {
            websiteContentRepository.save(content);
        }
    }
    
    private void initializeUsers() {
        // Create admin user
        Optional<User> existingAdmin = userRepository.findByUsername("admin");
        if (existingAdmin.isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@carrentpro.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ADMIN");
            admin.setActive(true);
            admin.setFullName("System Administrator");
            User savedAdmin = userRepository.save(admin);
            System.out.println("  ✓ Admin user created: " + savedAdmin.getUsername());
        } else {
            System.out.println("  ℹ Admin user already exists");
        }
        
        // Create a test customer user
        Optional<User> existingCustomer = userRepository.findByUsername("customer");
        if (existingCustomer.isEmpty()) {
            User customer = new User();
            customer.setUsername("customer");
            customer.setEmail("customer@carrentpro.com");
            customer.setPassword(passwordEncoder.encode("customer123"));
            customer.setRole("CUSTOMER");
            customer.setActive(true);
            customer.setFullName("Test Customer");
            customer.setPhone("+1-555-9999");
            User savedCustomer = userRepository.save(customer);
            System.out.println("  ✓ Test customer created: " + savedCustomer.getUsername());
        }
    }
    
    private Vehicle createVehicle(String name, String brand, String model, String licensePlate,
                                  Integer year, String color, String vehicleType, Integer seats,
                                  String transmission, String fuelType, BigDecimal dailyRate,
                                  String description, String status, String features,
                                  String imageUrl, Integer mileage, String location) {
        Vehicle vehicle = new Vehicle();
        vehicle.setName(name);
        vehicle.setBrand(brand);
        vehicle.setModel(model);
        vehicle.setLicensePlate(licensePlate);
        vehicle.setYear(year);
        vehicle.setColor(color);
        vehicle.setVehicleType(vehicleType);
        vehicle.setSeats(seats);
        vehicle.setTransmission(transmission);
        vehicle.setFuelType(fuelType);
        vehicle.setDailyRate(dailyRate);
        vehicle.setDescription(description);
        vehicle.setStatus(status);
        vehicle.setFeatures(features);
        vehicle.setImageUrl(imageUrl);
        vehicle.setMileage(mileage);
        vehicle.setLocation(location);
        return vehicle;
    }
    
    private Owner createOwner(String name, String position, String bio, String email,
                             String phone, String imageUrl, String linkedIn, String twitter,
                             Integer displayOrder) {
        Owner owner = new Owner();
        owner.setName(name);
        owner.setPosition(position);
        owner.setBio(bio);
        owner.setEmail(email);
        owner.setPhone(phone);
        owner.setImageUrl(imageUrl);
        owner.setSocialLinkedIn(linkedIn);
        owner.setSocialTwitter(twitter);
        owner.setDisplayOrder(displayOrder);
        owner.setActive(true);
        return owner;
    }
    
    private WebsiteContent createContent(String sectionKey, String title, String content,
                                        String imageUrl, String buttonText, String buttonLink,
                                        Integer displayOrder, String contentType) {
        WebsiteContent wc = new WebsiteContent();
        wc.setSectionKey(sectionKey);
        wc.setTitle(title);
        wc.setContent(content);
        wc.setImageUrl(imageUrl);
        wc.setButtonText(buttonText);
        wc.setButtonLink(buttonLink);
        wc.setDisplayOrder(displayOrder);
        wc.setContentType(contentType);
        wc.setActive(true);
        return wc;
    }
    
    private void initializeHomePageContent() {
        // Hero Section
        homePageContentRepository.save(createHomeContent("hero", "Rent Your Dream Car Today",
            "Experience premium luxury and ultimate convenience",
            "From sleek sedans to spacious SUVs - Find the perfect vehicle for every journey",
            "Browse 50+ Vehicles", "/vehicles", "🚗", null, null, null, 1));
        
        // Stats
        homePageContentRepository.save(createHomeContent("stat-1", "50+", null, null, null, null, "🚗", null, "50+", "Premium Vehicles", 1));
        homePageContentRepository.save(createHomeContent("stat-2", "4.9/5", null, null, null, null, "⭐", null, "4.9/5", "Customer Rating", 2));
        homePageContentRepository.save(createHomeContent("stat-3", "24/7", null, null, null, null, "🌍", null, "24/7", "Customer Support", 3));
        homePageContentRepository.save(createHomeContent("stat-4", "$29", null, null, null, null, "💰", null, "$29", "Starting Price/Day", 4));
        
        // Features
        homePageContentRepository.save(createHomeContent("feature-1", "Instant Booking",
            "Reserve your dream car in under 2 minutes", "Simple, fast, and hassle-free online booking system", null, null, "⚡", null, null, null, 1));
        homePageContentRepository.save(createHomeContent("feature-2", "100% Insured",
            "All vehicles fully insured", "Drive with complete peace of mind with comprehensive coverage", null, null, "🛡️", null, null, null, 2));
        homePageContentRepository.save(createHomeContent("feature-3", "Best Price Guarantee",
            "Competitive rates starting at $29/day", "No hidden fees, transparent pricing always", null, null, "💰", null, null, null, 3));
        homePageContentRepository.save(createHomeContent("feature-4", "Premium Fleet",
            "2024 latest models", "Luxury sedans, SUVs, and sports cars - All well-maintained", null, null, "🚗", null, null, null, 4));
        homePageContentRepository.save(createHomeContent("feature-5", "Smart Dashboard",
            "Manage bookings easily", "Intuitive mobile-friendly platform for all your needs", null, null, "📱", null, null, null, 5));
        homePageContentRepository.save(createHomeContent("feature-6", "5-Star Service",
            "Award-winning support 24/7", "Rated 4.9/5 by thousands of happy customers", null, null, "⭐", null, null, null, 6));
    }
    
    private void initializeTestimonials() {
        // Only ONE sample testimonial to demonstrate the system
        testimonialRepository.save(createTestimonial("Sarah Johnson", "Business Traveler",
            "Amazing service! The booking process was seamless and the car was in perfect condition. Will definitely use again!",
            5, "👩‍💼", 1));
    }
    
    private void initializeCustomers() {
        // Only ONE sample customer to demonstrate the system
        Customer customer = new Customer();
        customer.setFirstName("John");
        customer.setLastName("Doe");
        customer.setEmail("john.doe@example.com");
        customer.setPhone("+1-555-1234");
        customer.setAddress("123 Main Street");
        customer.setCity("New York");
        customer.setState("NY");
        customer.setZipCode("10001");
        customer.setCountry("USA");
        customer.setLicenseNumber("DL123456789");
        customer.setLicenseExpiry(java.time.LocalDate.now().plusYears(5));
        customer.setStatus("Active");
        customerRepository.save(customer);
    }
    
    private void initializeRentals() {
        // Sample rental for the BMW (5th vehicle which is marked as "Rented")
        List<Vehicle> vehicles = vehicleRepository.findAll();
        Optional<Customer> customerOpt = customerRepository.findAll().stream().findFirst();
        
        // Find the BMW (should be 5th vehicle if initialization order is maintained)
        Optional<Vehicle> bmwOpt = vehicles.stream()
            .filter(v -> "BMW".equals(v.getBrand()))
            .findFirst();
        
        if (bmwOpt.isPresent() && customerOpt.isPresent()) {
            Rental rental = new Rental();
            rental.setVehicle(bmwOpt.get());
            rental.setCustomer(customerOpt.get());
            rental.setRentalDate(java.time.LocalDate.now().minusDays(2));
            rental.setReturnDate(java.time.LocalDate.now().plusDays(5));
            rental.setDailyRate(new BigDecimal("95.00")); // BMW daily rate
            rental.setTotalDays(7);
            rental.setTotalAmount(new BigDecimal("665.00")); // 7 days * 95/day
            rental.setSecurityDeposit(new BigDecimal("300.00"));
            rental.setPickupLocation("Main Office");
            rental.setDropoffLocation("Main Office");
            rental.setStatus("Active");
            rental.setInitialMileage(5200);
            rental.setNotes("Premium luxury rental - Customer requested BMW 5 Series");
            rentalRepository.save(rental);
        }
    }
    
    private HomePageContent createHomeContent(String sectionKey, String title, String subtitle, 
                                             String description, String buttonText, String buttonLink,
                                             String icon, String imageUrl, String statNumber,
                                             String statLabel, Integer displayOrder) {
        HomePageContent content = new HomePageContent();
        content.setSectionKey(sectionKey);
        content.setTitle(title);
        content.setSubtitle(subtitle);
        content.setDescription(description);
        content.setButtonText(buttonText);
        content.setButtonLink(buttonLink);
        content.setIcon(icon);
        content.setImageUrl(imageUrl);
        content.setStatNumber(statNumber);
        content.setStatLabel(statLabel);
        content.setDisplayOrder(displayOrder);
        content.setActive(true);
        return content;
    }
    
    private Testimonial createTestimonial(String name, String role, String comment,
                                         Integer rating, String avatar, Integer displayOrder) {
        Testimonial testimonial = new Testimonial();
        testimonial.setName(name);
        testimonial.setRole(role);
        testimonial.setComment(comment);
        testimonial.setRating(rating);
        testimonial.setAvatar(avatar);
        testimonial.setDisplayOrder(displayOrder);
        testimonial.setActive(true);
        return testimonial;
    }
}
