package com.example.springproject.controller;

import com.example.springproject.model.Customer;
import com.example.springproject.model.User;
import com.example.springproject.repository.CustomerRepository;
import com.example.springproject.repository.UserRepository;
import com.example.springproject.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
public class AuthController {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthController(UserRepository userRepository,
                          CustomerRepository customerRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService,
                          AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> credentials) {
        String usernameOrEmail = credentials.get("username");
        String password = credentials.get("password");

        Map<String, Object> response = new HashMap<>();
        if (usernameOrEmail == null || password == null || usernameOrEmail.isBlank() || password.isBlank()) {
            response.put("success", false);
            response.put("error", "Username and password are required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(usernameOrEmail, password)
            );

            UserDetails principal = (UserDetails) authentication.getPrincipal();
            User user = userRepository.findByUsername(principal.getUsername())
                    .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

            Map<String, Object> claims = new HashMap<>();
            claims.put("role", user.getRole());
            claims.put("userId", user.getId());
            String token = jwtService.generateToken(principal, claims);

            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("id", user.getId());
            data.put("username", user.getUsername());
            data.put("email", user.getEmail());
            data.put("role", user.getRole());
            data.put("fullName", user.getFullName() != null ? user.getFullName() : "");

            response.put("success", true);
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (BadCredentialsException ex) {
            response.put("success", false);
            response.put("error", "Invalid credentials");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        } catch (Exception ex) {
            response.put("success", false);
            response.put("error", "Login failed");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> userData) {
        Map<String, Object> response = new HashMap<>();
        String username = userData.get("username");
        String email = userData.get("email");
        String password = userData.get("password");
        String fullName = userData.get("fullName");
        String phone = userData.get("phone");

        if (username == null || email == null || password == null
                || username.isBlank() || email.isBlank() || password.isBlank()) {
            response.put("success", false);
            response.put("error", "Username, email, and password are required");
            return ResponseEntity.badRequest().body(response);
        }

        if (password.length() < 6) {
            response.put("success", false);
            response.put("error", "Password must be at least 6 characters");
            return ResponseEntity.badRequest().body(response);
        }

        if (userRepository.findByUsername(username).isPresent()) {
            response.put("success", false);
            response.put("error", "Username already exists");
            return ResponseEntity.badRequest().body(response);
        }

        if (userRepository.findByEmail(email).isPresent()) {
            response.put("success", false);
            response.put("error", "Email already exists");
            return ResponseEntity.badRequest().body(response);
        }

        User user = new User();
        user.setUsername(username.trim());
        user.setEmail(email.trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("CUSTOMER");
        user.setActive(true);
        user.setFullName(fullName);
        user.setPhone(phone);
        User savedUser = userRepository.save(user);

        // Auto-create linked customer profile for rental booking
        Customer customer = new Customer();
        String[] names = (fullName != null && !fullName.isBlank() ? fullName : username).split(" ", 2);
        customer.setFirstName(names[0]);
        customer.setLastName(names.length > 1 ? names[1] : "Customer");
        customer.setEmail(savedUser.getEmail());
        customer.setPhone(phone != null && !phone.isBlank() ? phone : "N/A");
        customer.setStatus("Active");
        customer.setUser(savedUser);
        customerRepository.save(customer);

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", savedUser.getRole());
        claims.put("userId", savedUser.getId());
        UserDetails details = org.springframework.security.core.userdetails.User.builder()
                .username(savedUser.getUsername())
                .password(savedUser.getPassword())
                .roles("CUSTOMER")
                .build();
        String token = jwtService.generateToken(details, claims);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("id", savedUser.getId());
        data.put("username", savedUser.getUsername());
        data.put("email", savedUser.getEmail());
        data.put("role", savedUser.getRole());
        data.put("fullName", savedUser.getFullName() != null ? savedUser.getFullName() : "");

        response.put("success", true);
        response.put("data", data);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        if (authentication == null || !authentication.isAuthenticated()) {
            response.put("success", false);
            response.put("error", "Not authenticated");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        User user = userRepository.findByUsername(authentication.getName())
                .orElse(null);
        if (user == null) {
            response.put("success", false);
            response.put("error", "User not found");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("email", user.getEmail());
        data.put("role", user.getRole());
        data.put("fullName", user.getFullName() != null ? user.getFullName() : "");
        data.put("phone", user.getPhone());

        response.put("success", true);
        response.put("data", data);
        return ResponseEntity.ok(response);
    }
}
