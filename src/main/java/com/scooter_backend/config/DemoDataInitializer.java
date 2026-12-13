package com.scooter_backend.config;

import com.scooter_backend.entity.User;
import com.scooter_backend.enums.Role;
import com.scooter_backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Ilova ishga tushganda demo ADMIN va demo USER yaratadi (agar ular hali mavjud bo'lmasa).
 * O'chirish uchun: app.demo.enabled=false (yoki DEMO_ENABLED=false).
 */
@Component
@ConditionalOnProperty(name = "app.demo.enabled", havingValue = "true", matchIfMissing = true)
public class DemoDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.demo.admin.phone}")
    private String adminPhone;
    @Value("${app.demo.admin.password}")
    private String adminPassword;
    @Value("${app.demo.user.phone}")
    private String userPhone;
    @Value("${app.demo.user.password}")
    private String userPassword;

    public DemoDataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createIfMissing("Demo Admin", adminPhone, adminPassword, Role.ADMIN);
        createIfMissing("Demo User", userPhone, userPassword, Role.USER);
    }

    private void createIfMissing(String fullName, String phone, String rawPassword, Role role) {
        if (userRepository.existsByPhone(phone)) {
            log.info("Demo {} already exists: {}", role, phone);
            return;
        }
        User user = new User();
        user.setFullName(fullName);
        user.setPhone(phone);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setEnabled(true);
        userRepository.save(user);
        log.info("Demo {} created: {}", role, phone);
    }
}
