package com.example.springproject.config;

import com.example.springproject.model.*;
import com.example.springproject.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {
    
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final PageContentRepository pageContentRepository;
    private final PropertyRepository propertyRepository;
    private final TenantRepository tenantRepository;
    private final LeaseRepository leaseRepository;
    private final PaymentRepository paymentRepository;
    private final MaintenanceRequestRepository maintenanceRequestRepository;
    
    @Autowired
    public DataInitializer(ArticleRepository articleRepository, UserRepository userRepository, 
                          PageContentRepository pageContentRepository,
                          PropertyRepository propertyRepository,
                          TenantRepository tenantRepository,
                          LeaseRepository leaseRepository,
                          PaymentRepository paymentRepository,
                          MaintenanceRequestRepository maintenanceRequestRepository) {
        this.articleRepository = articleRepository;
        this.userRepository = userRepository;
        this.pageContentRepository = pageContentRepository;
        this.propertyRepository = propertyRepository;
        this.tenantRepository = tenantRepository;
        this.leaseRepository = leaseRepository;
        this.paymentRepository = paymentRepository;
        this.maintenanceRequestRepository = maintenanceRequestRepository;
    }
    
    @Override
    public void run(String... args) throws Exception {
        System.out.println("========================================");
        System.out.println("Initializing Database with Sample Data");
        System.out.println("========================================");
        
        // Initialize Articles if empty
        if (articleRepository.count() == 0) {
            initializeArticles();
            System.out.println("✓ Sample articles initialized: " + articleRepository.count() + " articles");
        } else {
            System.out.println("ℹ Articles already exist: " + articleRepository.count() + " articles");
        }
        
        // Initialize Users if empty
        if (userRepository.count() == 0) {
            initializeUsers();
            System.out.println("✓ Sample users initialized: " + userRepository.count() + " users");
        } else {
            System.out.println("ℹ Users already exist: " + userRepository.count() + " users");
        }
        
        // Initialize PageContent if empty
        if (pageContentRepository.count() == 0) {
            initializePageContent();
            System.out.println("✓ Page content initialized: " + pageContentRepository.count() + " pages");
        } else {
            System.out.println("ℹ Page content already exists: " + pageContentRepository.count() + " pages");
        }
        
        // Initialize Rental Management Data if empty
        if (propertyRepository.count() == 0) {
            initializeRentalData();
            System.out.println("✓ Rental management data initialized");
            System.out.println("  - Properties: " + propertyRepository.count());
            System.out.println("  - Tenants: " + tenantRepository.count());
            System.out.println("  - Leases: " + leaseRepository.count());
            System.out.println("  - Payments: " + paymentRepository.count());
            System.out.println("  - Maintenance Requests: " + maintenanceRequestRepository.count());
        } else {
            System.out.println("ℹ Rental management data already exists");
        }
        
        System.out.println("========================================");
        System.out.println("Database initialization completed!");
        System.out.println("========================================");
    }
    
    private void initializeArticles() {
        Article[] articles = {
            createArticle("Next.js 14 Released", 
                "The latest version of Next.js brings improved performance and new features.", 
                "Framework", "2024-01-15"),
            createArticle("React Server Components", 
                "Learn how to build faster applications with React Server Components.", 
                "React", "2024-01-10"),
            createArticle("Tailwind CSS Tips", 
                "Master utility-first CSS with these advanced Tailwind CSS techniques.", 
                "Styling", "2024-01-05"),
            createArticle("TypeScript Best Practices", 
                "Write safer and more maintainable code with TypeScript best practices.", 
                "TypeScript", "2023-12-28"),
            createArticle("Spring Boot Integration", 
                "Successfully connected Next.js frontend with Spring Boot backend API.", 
                "Full Stack", "2024-01-20"),
            createArticle("MySQL Database Setup", 
                "Learn how to configure MySQL database with Spring Boot application.", 
                "Database", "2024-01-22"),
            createArticle("RESTful API Design", 
                "Best practices for designing RESTful APIs that scale.", 
                "Backend", "2024-01-18"),
            createArticle("React Hooks Deep Dive", 
                "Understanding useState, useEffect, and custom hooks in React.", 
                "React", "2024-01-12"),
            createArticle("Docker for Developers", 
                "Containerize your applications with Docker for easy deployment.", 
                "DevOps", "2024-01-08"),
            createArticle("GraphQL vs REST", 
                "Comparing GraphQL and REST APIs: When to use each approach.", 
                "API", "2024-01-06")
        };
        
        for (Article article : articles) {
            articleRepository.save(article);
        }
    }
    
    private void initializeUsers() {
        User[] users = {
            createUser("John Doe", "john.doe@example.com", "+1-555-0101"),
            createUser("Jane Smith", "jane.smith@example.com", "+1-555-0102"),
            createUser("Mike Johnson", "mike.johnson@example.com", "+1-555-0103"),
            createUser("Sarah Williams", "sarah.williams@example.com", "+1-555-0104"),
            createUser("David Brown", "david.brown@example.com", "+1-555-0105"),
            createUser("Emma Davis", "emma.davis@example.com", "+1-555-0106"),
            createUser("Chris Wilson", "chris.wilson@example.com", "+1-555-0107"),
            createUser("Lisa Anderson", "lisa.anderson@example.com", "+1-555-0108")
        };
        
        for (User user : users) {
            userRepository.save(user);
        }
    }
    
    private Article createArticle(String title, String description, String category, String date) {
        Article article = new Article();
        article.setTitle(title);
        article.setDescription(description);
        article.setCategory(category);
        article.setDate(date);
        return article;
    }
    
    private User createUser(String name, String email, String phone) {
        User user = new User();
        user.setUsername(name.toLowerCase().replace(" ", ".")); // Convert name to username format
        user.setFullName(name);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword("password123"); // Default password - should be hashed in production
        user.setRole("CUSTOMER");
        user.setActive(true);
        return user;
    }
    
    private void initializePageContent() {
        // Home page content
        PageContent homePage = new PageContent();
        homePage.setPageKey("home");
        homePage.setTitle("Page One");
        homePage.setDescription("Welcome to the first page of your Next.js application. Click the button below to navigate to Page Two.");
        homePage.setButtonText("Go to Page Two →");
        homePage.setButtonLink("/page-two");
        homePage.setIconType("home");
        homePage.setBackgroundColor("from-blue-50 to-indigo-100");
        homePage.setIconColor("blue");
        homePage.setFooterText("Built with Next.js, TypeScript, and Tailwind CSS");
        homePage.setActive(true);
        pageContentRepository.save(homePage);
        
        // Page Two content
        PageContent pageTwo = new PageContent();
        pageTwo.setPageKey("page-two");
        pageTwo.setTitle("Page Two");
        pageTwo.setDescription("Data fetched successfully from server action!");
        pageTwo.setButtonText("← Back to Page One");
        pageTwo.setButtonLink("/");
        pageTwo.setIconType("shield");
        pageTwo.setBackgroundColor("from-purple-50 to-pink-100");
        pageTwo.setIconColor("purple");
        pageTwo.setFooterText("Data fetched using Next.js Server Actions");
        pageTwo.setActive(true);
        pageContentRepository.save(pageTwo);
    }
    
    private void initializeRentalData() {
        // Create Properties
        Property prop1 = createProperty("Sunset Apartments - Unit 101", "123 Main Street", "San Francisco", "CA", "94102",
            "Apartment", 2, 1, 850, new BigDecimal("2500.00"), "Beautiful 2-bedroom apartment with city views", "Available",
            "Parking, Laundry, Elevator", null);
        Property prop2 = createProperty("Ocean View Condo", "456 Beach Boulevard", "Los Angeles", "CA", "90210",
            "Condo", 3, 2, 1200, new BigDecimal("3500.00"), "Spacious condo with ocean view", "Rented",
            "Parking, Pool, Gym, Balcony", null);
        Property prop3 = createProperty("Downtown Loft", "789 Urban Avenue", "New York", "NY", "10001",
            "Loft", 1, 1, 650, new BigDecimal("3200.00"), "Modern loft in heart of downtown", "Available",
            "High Ceilings, Exposed Brick, Parking", null);
        Property prop4 = createProperty("Garden House", "321 Green Street", "Seattle", "WA", "98101",
            "House", 4, 3, 2000, new BigDecimal("4200.00"), "Family home with large garden", "Rented",
            "Garage, Garden, Fireplace, Basement", null);
        Property prop5 = createProperty("Riverside Apartment", "654 River Road", "Portland", "OR", "97201",
            "Apartment", 2, 2, 950, new BigDecimal("2800.00"), "Cozy apartment near the river", "Maintenance",
            "Parking, Laundry, Pet Friendly", null);
        
        prop1 = propertyRepository.save(prop1);
        prop2 = propertyRepository.save(prop2);
        prop3 = propertyRepository.save(prop3);
        prop4 = propertyRepository.save(prop4);
        prop5 = propertyRepository.save(prop5);
        
        // Create Tenants
        Tenant tenant1 = createTenant("John", "Smith", "john.smith@email.com", "+1-555-1001",
            "+1-555-1002", LocalDate.of(1985, 5, 15), "Jane Smith", "+1-555-1003",
            "100 First St", "San Francisco", "CA", "94102", "Employed", "Tech Corp", "+1-555-2001",
            "Reliable tenant, always pays on time", "Active");
        Tenant tenant2 = createTenant("Emily", "Johnson", "emily.johnson@email.com", "+1-555-2001",
            null, LocalDate.of(1990, 8, 22), "Robert Johnson", "+1-555-2002",
            "200 Second Ave", "Los Angeles", "CA", "90210", "Self-Employed", "Freelance Design", "+1-555-3001",
            "Works from home, quiet tenant", "Active");
        Tenant tenant3 = createTenant("Michael", "Williams", "michael.williams@email.com", "+1-555-3001",
            null, LocalDate.of(1988, 3, 10), "Sarah Williams", "+1-555-3002",
            "300 Third Blvd", "Seattle", "WA", "98101", "Employed", "Amazon", "+1-555-4001",
            "Family with two children", "Active");
        
        tenant1 = tenantRepository.save(tenant1);
        tenant2 = tenantRepository.save(tenant2);
        tenant3 = tenantRepository.save(tenant3);
        
        // Create Leases
        Lease lease1 = createLease(prop2, tenant1, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31),
            new BigDecimal("3500.00"), new BigDecimal("7000.00"), null, 12, "Active",
            null, "Standard lease terms apply. No pets allowed.", "1", new BigDecimal("100.00"), 5,
            "First lease, excellent tenant");
        Lease lease2 = createLease(prop4, tenant3, LocalDate.of(2023, 6, 1), LocalDate.of(2024, 5, 31),
            new BigDecimal("4200.00"), new BigDecimal("8400.00"), new BigDecimal("500.00"), 12, "Active",
            null, "Pet deposit for one dog. Garden maintenance included.", "1", new BigDecimal("150.00"), 5,
            "Renewal lease, family tenants");
        
        lease1 = leaseRepository.save(lease1);
        lease2 = leaseRepository.save(lease2);
        
        // Create Payments - Commented out as Payment now requires Rental instead of Lease
        // Payments will be created through vehicle rentals in VehicleDataInitializer
        /*
        paymentRepository.save(createPayment(lease1, LocalDate.of(2024, 1, 1), new BigDecimal("3500.00"),
            "Bank Transfer", "Completed", "TXN-001", LocalDate.of(2024, 1, 1), "January rent payment", null, null, "Rent"));
        paymentRepository.save(createPayment(lease1, LocalDate.of(2024, 2, 1), new BigDecimal("3500.00"),
            "Bank Transfer", "Completed", "TXN-002", LocalDate.of(2024, 2, 1), "February rent payment", null, null, "Rent"));
        paymentRepository.save(createPayment(lease1, LocalDate.of(2024, 3, 1), new BigDecimal("3500.00"),
            "Bank Transfer", "Completed", "TXN-003", LocalDate.of(2024, 3, 1), "March rent payment", null, null, "Rent"));
        paymentRepository.save(createPayment(lease1, LocalDate.of(2024, 4, 5), new BigDecimal("3600.00"),
            "Bank Transfer", "Completed", "TXN-004", LocalDate.of(2024, 4, 1), "April rent + late fee", new BigDecimal("100.00"), null, "Rent"));
        paymentRepository.save(createPayment(lease1, LocalDate.of(2024, 5, 1), new BigDecimal("3500.00"),
            "Bank Transfer", "Pending", "TXN-005", LocalDate.of(2024, 5, 1), "May rent payment", null, null, "Rent"));
        
        paymentRepository.save(createPayment(lease2, LocalDate.of(2024, 1, 1), new BigDecimal("4200.00"),
            "Check", "Completed", "CHK-001", LocalDate.of(2024, 1, 1), "January rent payment", null, null, "Rent"));
        paymentRepository.save(createPayment(lease2, LocalDate.of(2024, 2, 1), new BigDecimal("4200.00"),
            "Check", "Completed", "CHK-002", LocalDate.of(2024, 2, 1), "February rent payment", null, null, "Rent"));
        paymentRepository.save(createPayment(lease2, LocalDate.of(2024, 3, 1), new BigDecimal("4200.00"),
            "Check", "Completed", "CHK-003", LocalDate.of(2024, 3, 1), "March rent payment", null, null, "Rent"));
        paymentRepository.save(createPayment(lease2, LocalDate.of(2024, 4, 1), new BigDecimal("4200.00"),
            "Check", "Completed", "CHK-004", LocalDate.of(2024, 4, 1), "April rent payment", null, null, "Rent"));
        */
        
        // Create Maintenance Requests
        maintenanceRequestRepository.save(createMaintenanceRequest(prop2, tenant1, "Leaky Faucet in Kitchen",
            "The kitchen faucet has been leaking for the past week. Water is dripping constantly.", "Medium", "Open",
            LocalDate.now().plusDays(3), null, "Plumbing", new BigDecimal("150.00"), null, "ABC Plumbing", null, null));
        maintenanceRequestRepository.save(createMaintenanceRequest(prop4, tenant3, "AC Not Working",
            "The air conditioning unit stopped working yesterday. It's getting very hot inside.", "High", "In Progress",
            LocalDate.now().plusDays(1), null, "HVAC", new BigDecimal("500.00"), null, "Cool Air Services", null, null));
        maintenanceRequestRepository.save(createMaintenanceRequest(prop5, null, "Broken Window",
            "Window in bedroom is broken, needs replacement before new tenant moves in.", "Medium", "Completed",
            LocalDate.now().minusDays(5), LocalDate.now().minusDays(1), "Structural", new BigDecimal("300.00"),
            new BigDecimal("280.00"), "Window World", "Window replaced successfully", null));
    }
    
    private Property createProperty(String name, String address, String city, String state, String zipCode,
                                   String propertyType, Integer bedrooms, Integer bathrooms, Integer squareFootage,
                                   BigDecimal monthlyRent, String description, String status, String amenities, String imageUrl) {
        Property property = new Property();
        property.setName(name);
        property.setAddress(address);
        property.setCity(city);
        property.setState(state);
        property.setZipCode(zipCode);
        property.setPropertyType(propertyType);
        property.setBedrooms(bedrooms);
        property.setBathrooms(bathrooms);
        property.setSquareFootage(squareFootage);
        property.setMonthlyRent(monthlyRent);
        property.setDescription(description);
        property.setStatus(status);
        property.setAmenities(amenities);
        property.setImageUrl(imageUrl);
        return property;
    }
    
    private Tenant createTenant(String firstName, String lastName, String email, String phone, String alternatePhone,
                               LocalDate dateOfBirth, String emergencyContactName, String emergencyContactPhone,
                               String address, String city, String state, String zipCode, String employmentStatus,
                               String employerName, String employerPhone, String notes, String status) {
        Tenant tenant = new Tenant();
        tenant.setFirstName(firstName);
        tenant.setLastName(lastName);
        tenant.setEmail(email);
        tenant.setPhone(phone);
        tenant.setAlternatePhone(alternatePhone);
        tenant.setDateOfBirth(dateOfBirth);
        tenant.setEmergencyContactName(emergencyContactName);
        tenant.setEmergencyContactPhone(emergencyContactPhone);
        tenant.setAddress(address);
        tenant.setCity(city);
        tenant.setState(state);
        tenant.setZipCode(zipCode);
        tenant.setEmploymentStatus(employmentStatus);
        tenant.setEmployerName(employerName);
        tenant.setEmployerPhone(employerPhone);
        tenant.setNotes(notes);
        tenant.setStatus(status);
        return tenant;
    }
    
    private Lease createLease(Property property, Tenant tenant, LocalDate startDate, LocalDate endDate,
                             BigDecimal monthlyRent, BigDecimal securityDeposit, BigDecimal petDeposit,
                             Integer leaseTermMonths, String status, LocalDate renewalDate, String terms,
                             String paymentDay, BigDecimal lateFee, Integer gracePeriodDays, String notes) {
        Lease lease = new Lease();
        lease.setProperty(property);
        lease.setTenant(tenant);
        lease.setStartDate(startDate);
        lease.setEndDate(endDate);
        lease.setMonthlyRent(monthlyRent);
        lease.setSecurityDeposit(securityDeposit);
        lease.setPetDeposit(petDeposit);
        lease.setLeaseTermMonths(leaseTermMonths);
        lease.setStatus(status);
        lease.setRenewalDate(renewalDate);
        lease.setTerms(terms);
        lease.setPaymentDay(paymentDay);
        lease.setLateFee(lateFee);
        lease.setGracePeriodDays(gracePeriodDays);
        lease.setNotes(notes);
        return lease;
    }
    
    // Payment creation method - now uses Rental instead of Lease
    // This method is kept for reference but payments are now created through vehicle rentals
    private Payment createPayment(com.example.springproject.model.Rental rental, LocalDate paymentDate, BigDecimal amount, String paymentMethod,
                                 String status, String referenceNumber, LocalDate dueDate, String notes,
                                 String transactionId, BigDecimal lateFee, String paymentType) {
        Payment payment = new Payment();
        payment.setRental(rental);
        payment.setPaymentDate(paymentDate);
        payment.setAmount(amount);
        payment.setPaymentMethod(paymentMethod);
        payment.setStatus(status);
        payment.setReferenceNumber(referenceNumber);
        payment.setDueDate(dueDate);
        payment.setNotes(notes);
        payment.setTransactionId(transactionId);
        payment.setLateFee(lateFee);
        payment.setPaymentType(paymentType);
        return payment;
    }
    
    private MaintenanceRequest createMaintenanceRequest(Property property, Tenant tenant, String title,
                                                       String description, String priority, String status,
                                                       LocalDate scheduledDate, LocalDate completedDate,
                                                       String category, BigDecimal estimatedCost, BigDecimal actualCost,
                                                       String assignedTo, String notes, String imageUrl) {
        MaintenanceRequest request = new MaintenanceRequest();
        request.setProperty(property);
        request.setTenant(tenant);
        request.setTitle(title);
        request.setDescription(description);
        request.setPriority(priority);
        request.setStatus(status);
        request.setScheduledDate(scheduledDate);
        request.setCompletedDate(completedDate);
        request.setCategory(category);
        request.setEstimatedCost(estimatedCost);
        request.setActualCost(actualCost);
        request.setAssignedTo(assignedTo);
        request.setNotes(notes);
        request.setImageUrl(imageUrl);
        return request;
    }
}
