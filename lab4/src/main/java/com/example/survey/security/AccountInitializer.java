package com.example.survey.security;

import com.example.survey.domain.Role;
import com.example.survey.domain.User;
import com.example.survey.repo.UserRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

// Пароли берутся из переменных окружения, в репозитории их нет
@Component
public class AccountInitializer implements ApplicationRunner {
    private final UserRepo users;
    private final PasswordEncoder encoder;
    private final String adminPassword;
    private final String demoPassword;

    public AccountInitializer(UserRepo users, PasswordEncoder encoder,
                              @Value("${app.admin-password}") String adminPassword,
                              @Value("${app.demo-password}") String demoPassword) {
        this.users = users;
        this.encoder = encoder;
        this.adminPassword = adminPassword;
        this.demoPassword = demoPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!adminPassword.isBlank() && !users.existsByUsernameIgnoreCase("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setFullName("Administrator");
            admin.setRole(Role.ADMIN);
            admin.setPasswordHash(encoder.encode(adminPassword));
            users.save(admin);
        }
        if (demoPassword.isBlank()) return;
        for (String name : List.of("ivan", "anna")) {
            users.findByUsernameIgnoreCase(name)
                .filter(u -> u.getPasswordHash() == null)
                .ifPresent(u -> {
                    u.setPasswordHash(encoder.encode(demoPassword));
                    users.save(u);
                });
        }
    }
}
