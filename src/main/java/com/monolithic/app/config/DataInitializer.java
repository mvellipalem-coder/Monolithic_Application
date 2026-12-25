package com.monolithic.app.config;


import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.monolithic.app.entity.Role;
import com.monolithic.app.entity.User;
import com.monolithic.app.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner createUsers(
            UserRepository repository,
            PasswordEncoder encoder) {

        return args -> {

            if (repository.findByUsername("admin").isEmpty()) {

                User admin = new User();

                admin.setUsername("admin");
                admin.setPassword(encoder.encode("admin123"));
                admin.setRole(Role.ADMIN);

                repository.save(admin);
            }

            if (repository.findByUsername("madhu").isEmpty()) {

                User user = new User();

                user.setUsername("madhu");
                user.setPassword(encoder.encode("user123"));
                user.setRole(Role.USER);

                repository.save(user);
            }
        };
    }
}