package com.skillconnect.auth.config;

import com.skillconnect.auth.model.Role;
import com.skillconnect.auth.model.User;
import com.skillconnect.auth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    CommandLineRunner seedDefaultUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByEmailIgnoreCase("admin@skillconnect.com")) {
                userRepository.save(new User(
                        null,
                        "Platform Admin",
                        "admin@skillconnect.com",
                        passwordEncoder.encode("Admin@123"),
                        Role.ADMIN
                ));
            }
            if (!userRepository.existsByEmailIgnoreCase("student@skillconnect.com")) {
                userRepository.save(new User(
                        null,
                        "Aarav Sharma",
                        "student@skillconnect.com",
                        passwordEncoder.encode("Student@123"),
                        Role.STUDENT
                ));
            }
        };
    }
}
