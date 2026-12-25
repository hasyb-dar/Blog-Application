package org.example.config;

import lombok.RequiredArgsConstructor;
import org.example.entity.*;
import org.example.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;
        create("Admin", "haseeb@gmail.com", "haseeb123", Role.ADMIN);
        create("Jane Author", "shivam@blog.com", "shivam123", Role.AUTHOR);
    }

    private void create(String name, String email, String rawPassword, Role role) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(encoder.encode(rawPassword));
        u.setRole(role);
        userRepository.save(u);
    }
}