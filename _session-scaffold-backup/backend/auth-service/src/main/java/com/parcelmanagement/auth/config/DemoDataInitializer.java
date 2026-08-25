package com.parcelmanagement.auth.config;

import com.parcelmanagement.auth.model.Role;
import com.parcelmanagement.auth.model.User;
import com.parcelmanagement.auth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DemoDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;

    public DemoDataInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (!userRepository.existsByUserId("customer1")) {
            userRepository.save(new User("customer1", "$2b$12$K6GkxEzSYFT8S5lhNLqavOBnGJ3vDmPnmzrRr43k1U/G7IpkFDw8K", Role.CUSTOMER));
        }
        if (!userRepository.existsByUserId("officer1")) {
            userRepository.save(new User("officer1", "$2b$12$K6GkxEzSYFT8S5lhNLqavOBnGJ3vDmPnmzrRr43k1U/G7IpkFDw8K", Role.OFFICER));
        }
    }
}
