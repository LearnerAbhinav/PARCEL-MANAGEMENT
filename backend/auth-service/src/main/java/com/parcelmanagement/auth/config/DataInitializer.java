package com.parcelmanagement.auth.config;

import com.parcelmanagement.auth.model.Role;
import com.parcelmanagement.auth.model.User;
import com.parcelmanagement.auth.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public CommandLineRunner initDefaultUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // Seed default officers
            if (!userRepository.existsByUserId("officer1")) {
                userRepository.save(new User("officer1", passwordEncoder.encode("Password@123"), Role.OFFICER));
                log.info("Default officer seeded: userId=officer1, password=Password@123");
            }
            if (!userRepository.existsByUserId("offic1")) {
                userRepository.save(new User("offic1", passwordEncoder.encode("Officer@123"), Role.OFFICER));
                log.info("Default officer seeded: userId=offic1, password=Officer@123");
            }

            // Seed default customers
            if (!userRepository.existsByUserId("customer1")) {
                userRepository.save(new User("customer1", passwordEncoder.encode("Password@123"), Role.CUSTOMER));
                log.info("Default customer seeded: userId=customer1, password=Password@123");
            }
            if (!userRepository.existsByUserId("cust1")) {
                userRepository.save(new User("cust1", passwordEncoder.encode("Password@123"), Role.CUSTOMER));
                log.info("Default customer seeded: userId=cust1, password=Password@123");
            }
        };
    }
}
