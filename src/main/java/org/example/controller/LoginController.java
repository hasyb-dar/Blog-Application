package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.entity.Role;
import org.example.entity.User;
import org.example.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class LoginController {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String name,
                           @RequestParam String email,
                           @RequestParam String password,
                           Model model) {
        String cleanEmail = email.trim().toLowerCase();

        if (name.isBlank() || password.length() < 6) {
            model.addAttribute("error", "Name is required and the password needs at least 6 characters");
            return "register";
        }
        if (userRepository.findByEmail(cleanEmail).isPresent()) {
            model.addAttribute("error", "That email is already registered");
            return "register";
        }

        User u = new User();
        u.setName(name.trim());
        u.setEmail(cleanEmail);
        u.setPassword(encoder.encode(password));
        u.setRole(Role.AUTHOR);
        userRepository.save(u);

        return "redirect:/login?registered";
    }
}