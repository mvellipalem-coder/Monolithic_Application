package com.monolithic.app.controller;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.monolithic.app.entity.User;
import com.monolithic.app.repository.UserRepository;

@Controller
public class LoginController {

    private final UserRepository repository;

    public LoginController(UserRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {

        String username = authentication.getName();

        User user = repository.findByUsername(username)
                .orElseThrow(() ->
                    new RuntimeException("User not found"));

        model.addAttribute("userId", user.getUserid());

        model.addAttribute("username", user.getUsername());

        model.addAttribute("role", user.getRole());

        return "dashboard";
    }
}