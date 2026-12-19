package com.kirito.salonapp.config;

import com.kirito.salonapp.entity.Role;
import com.kirito.salonapp.entity.ServiceItem;
import com.kirito.salonapp.entity.User;
import com.kirito.salonapp.repository.ServiceItemRepository;
import com.kirito.salonapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.seed-email}")
    private String adminEmail;

    @Value("${app.admin.seed-password}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        seedAdmin();
        seedServices();
    }

    private void seedAdmin() {
        if (userRepository.existsByEmail(adminEmail)) {
            return;
        }

        User admin = User.builder()
                .name("Achi Salon Admin")
                .email(adminEmail)
                .phone("")
                .passwordHash(passwordEncoder.encode(adminPassword))
                .role(Role.ADMIN)
                .pointsBalance(0)
                .build();

        userRepository.save(admin);
    }

    private void seedServices() {
        if (serviceItemRepository.count() > 0) {
            return;
        }

        List<ServiceItem> placeholders = List.of(
                ServiceItem.builder().name("Haircut & Style").description("Wash, cut and blow-dry styled to your look.").price(new BigDecimal("300.00")).category("Hair").isActive(true).build(),
                ServiceItem.builder().name("Hair Color").description("Full color or highlights with a gentle formula.").price(new BigDecimal("1200.00")).category("Hair").isActive(true).build(),
                ServiceItem.builder().name("Manicure").description("Nail shaping, cuticle care and polish.").price(new BigDecimal("250.00")).category("Nails").isActive(true).build(),
                ServiceItem.builder().name("Pedicure").description("Foot soak, scrub, nail care and polish.").price(new BigDecimal("300.00")).category("Nails").isActive(true).build(),
                ServiceItem.builder().name("Facial Treatment").description("Deep cleanse, exfoliation and hydrating mask.").price(new BigDecimal("800.00")).category("Skin").isActive(true).build()
        );

        serviceItemRepository.saveAll(placeholders);
    }
}
