package com.estatehub.user.config;

import com.estatehub.user.entity.UserProfile;
import com.estatehub.user.repository.UserProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);
    private final UserProfileRepository repository;

    public DataInitializer(UserProfileRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        seed(1L, "EstateHub Admin", "admin@estatehub.com", "+91-9000000001", "ADMIN", "Vijayawada",
                "MG Road, Labbipet, Vijayawada", "Platform Administrator for EstateHub.", "EstateHub HQ", "ADMIN-001", true);
        seed(2L, "Ravi Kumar", "ravi.agent@estatehub.com", "+91-9848012345", "AGENT", "Vijayawada",
                "Benz Circle, Vijayawada, AP", "Senior residential & commercial advisor specializing in Vijayawada 2BHK/3BHK apartments and gated communities.",
                "Krishna Valley Realty", "AP-RERA-2024-8821", true);
        seed(3L, "Priya Sharma", "priya.agent@estatehub.com", "+91-9849054321", "AGENT", "Hyderabad",
                "Gachibowli, Hyderabad, TS", "Luxury villas, IT corridor rentals and investment properties across Hyderabad & Visakhapatnam.",
                "Deccan Prime Estates", "TS-RERA-2024-4410", true);
        seed(4L, "Arjun Reddy", "arjun.customer@estatehub.com", "+91-9701122334", "CUSTOMER", "Vijayawada",
                "Patamata, Vijayawada, AP", "Looking for a modern 2BHK apartment in Vijayawada.", null, null, false);
    }

    private void seed(Long authId, String name, String email, String phone, String role, String city,
                      String address, String bio, String agency, String license, boolean verified) {
        if (repository.findByAuthUserId(authId).isEmpty() && repository.findByEmailIgnoreCase(email).isEmpty()) {
            UserProfile p = new UserProfile();
            p.setAuthUserId(authId);
            p.setFullName(name);
            p.setEmail(email);
            p.setPhone(phone);
            p.setRole(role);
            p.setCity(city);
            p.setAddress(address);
            p.setBio(bio);
            p.setAgencyName(agency);
            p.setLicenseNumber(license);
            p.setVerified(verified);
            p.setActive(true);
            repository.save(p);
            log.info("Seeded profile: {} ({})", email, role);
        }
    }
}
