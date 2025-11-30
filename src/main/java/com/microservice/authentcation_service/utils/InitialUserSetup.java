package com.microservice.authentcation_service.utils;

import com.microservice.authentcation_service.models.User;
import com.microservice.authentcation_service.repositories.UserRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class InitialUserSetup implements CommandLineRunner {

    private  final PasswordEncoder passwordEncoder;
    private final UserRepo userRepository;

    public InitialUserSetup(UserRepo userRepository,PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        String defaultUsername = "admin";
        String defaultPassword = "password";
        String defaultEmail = "admin@gmail.com";
        List<String> roles = new ArrayList<>();
        roles.add("USER");
        roles.add("ROLE_ADMIN");
        Optional<User> existingUser = userRepository.findByEmail(defaultEmail);

        if (existingUser.isEmpty()) {
            User newUser = new User();
            newUser.setUsername(defaultUsername);
            newUser.setPassword(passwordEncoder.encode(defaultPassword));

            newUser.setRoles(roles);
            newUser.setEmail(defaultEmail);

            userRepository.save(newUser);
            System.out.println("Default user 'admin' created.");
        } else {
            System.out.println("Default user 'admin' already exists.");
        }
    }
}