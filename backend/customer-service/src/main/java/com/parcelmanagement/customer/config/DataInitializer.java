package com.parcelmanagement.customer.config;

import com.parcelmanagement.customer.model.Customer;
import com.parcelmanagement.customer.model.CustomerPreference;
import com.parcelmanagement.customer.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public CommandLineRunner initDefaultCustomer(CustomerRepository customerRepository) {
        return args -> {
            if (!customerRepository.existsByUserId("customer1")) {
                Customer customer = new Customer(
                        "customer1",
                        "John Doe",
                        "customer1@parcelmanagement.com",
                        "+91",
                        "9876543210",
                        "123 Innovation Way, Tech Park, Suite 400",
                        "560001",
                        "560001"
                );
                CustomerPreference preference = new CustomerPreference(true, true, true);
                customer.setPreference(preference);
                customerRepository.save(customer);
                log.info("Default customer profile seeded for customer1");
            }

            if (!customerRepository.existsByUserId("cust1")) {
                Customer customer = new Customer(
                        "cust1",
                        "John Doe",
                        "cust1@parcelmanagement.com",
                        "+91",
                        "9876543210",
                        "123 Market St, San Francisco, CA",
                        "94105",
                        "94105"
                );
                CustomerPreference preference = new CustomerPreference(true, true, true);
                customer.setPreference(preference);
                customerRepository.save(customer);
                log.info("Default customer profile seeded for cust1");
            }
        };
    }
}
