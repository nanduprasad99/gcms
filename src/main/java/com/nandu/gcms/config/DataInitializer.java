package com.nandu.gcms.config;

import com.nandu.gcms.entity.User;
import com.nandu.gcms.enums.Role;
import com.nandu.gcms.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner createUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // Create ADMIN
            if (!userRepository.existsByUsername("admin")) {

                User admin = new User();

                admin.setUsername("admin");
                admin.setPassword(
                        passwordEncoder.encode("admin123")
                );
                admin.setRole(Role.ADMIN);
                admin.setActive(true);

                userRepository.save(admin);
            }

            // Create STAFF - Ravi
            if (!userRepository.existsByUsername("ravi")) {

                User staff = new User();

                staff.setUsername("ravi");
                staff.setPassword(
                        passwordEncoder.encode("ravi123")
                );
                staff.setRole(Role.STAFF);
                staff.setActive(true);

                userRepository.save(staff);
            }
        };
    }
}