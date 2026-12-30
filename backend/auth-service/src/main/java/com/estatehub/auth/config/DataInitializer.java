package com.estatehub.auth.config;

import com.estatehub.auth.entity.Role;
import com.estatehub.auth.entity.UserCredential;
import com.estatehub.auth.repository.UserCredentialRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserCredentialRepository repository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserCredentialRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUser("EstateHub Admin", "admin@estatehub.com", "Admin@123", "+91-9000000001", Role.ADMIN, "Vijayawada", "EstateHub HQ");
        seedUser("Ravi Kumar", "ravi.agent@estatehub.com", "Agent@123", "+91-9848012345", Role.AGENT, "Vijayawada", "Krishna Valley Realty");
        seedUser("Priya Sharma", "priya.agent@estatehub.com", "Agent@123", "+91-9849054321", Role.AGENT, "Hyderabad", "Deccan Prime Estates");
        seedUser("Arjun Reddy", "arjun.customer@estatehub.com", "Customer@123", "+91-9701122334", Role.CUSTOMER, "Vijayawada", null);
    }

    private void seedUser(String name, String email, String rawPass, String phone, Role role, String city, String agency) {
        if (!repository.existsByEmailIgnoreCase(email)) {
            UserCredential user = new UserCredential();
            user.setFullName(name);
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(rawPass));
            user.setPhone(phone);
            user.setRole(role);
            user.setCity(city);
            user.setAgencyName(agency);
            user.setActive(true);
            repository.save(user);
            log.info("Seeded {} account: {}", role, email);
        }
    }
}
