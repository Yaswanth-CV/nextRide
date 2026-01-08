package com.example.carrental.config;

import com.example.carrental.model.User;
import com.example.carrental.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) {
        // Check if admin already exists
        if (userRepository.findByEmail("admin@nextride.com").isEmpty()) {
            User admin = new User();
            admin.setEmail("admin@nextride.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ADMIN");
            userRepository.save(admin);
            System.out.println("========================================");
            System.out.println("ADMIN ACCOUNT CREATED!");
            System.out.println("Email: admin@nextride.com");
            System.out.println("Password: admin123");
            System.out.println("========================================");
        }
    }
}
