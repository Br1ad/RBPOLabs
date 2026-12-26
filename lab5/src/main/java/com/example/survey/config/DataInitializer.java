package com.example.survey.config;

import com.example.survey.domain.*;
import com.example.survey.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserRepo userRepo;
    private final SurveyRepo surveyRepo;
    private final QuestionRepo questionRepo;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepo userRepo, SurveyRepo surveyRepo,
                           QuestionRepo questionRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.surveyRepo = surveyRepo;
        this.questionRepo = questionRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        User admin = ensureUser("admin", "System Administrator", "Admin123!", Role.ADMIN, true, false);
        User ivan = ensureUser("ivan", "Ivan Petrov", "Ivan123!", Role.ORGANIZER, true, false);
        ensureUser("anna", "Anna Smirnova", "Anna123!", Role.RESPONDENT, true, false);
        ensureUser("blocked", "Blocked User", "Blocked123!", Role.RESPONDENT, true, true);

        if (surveyRepo.count() == 0) {
            Survey s = new Survey();
            s.setTitle("Опрос по ИБ (черновик)");
            s.setAuthor(ivan);
            s.setStartsAt(Instant.parse("2026-12-19T00:00:00Z"));
            s.setEndsAt(Instant.parse("2026-12-31T23:59:59Z"));
            s.setStatus(SurveyStatus.DRAFT);
            Survey saved = surveyRepo.save(s);

            SurveyQuestion q1 = new SurveyQuestion();
            q1.setSurvey(saved);
            q1.setText("Используете ли вы 2FA?");
            q1.setRequired(true);
            q1.setAllowedOptionsJson("[\"Да\",\"Нет\"]");
            questionRepo.save(q1);

            SurveyQuestion q2 = new SurveyQuestion();
            q2.setSurvey(saved);
            q2.setText("Как часто меняете пароли?");
            q2.setRequired(false);
            q2.setAllowedOptionsJson("[\"Раз в месяц\",\"Раз в год\",\"Никогда\"]");
            questionRepo.save(q2);
        }
    }

    private User ensureUser(String username, String fullName, String rawPassword,
                            Role role, boolean enabled, boolean locked) {
        return userRepo.findByUsername(username).orElseGet(() -> {
            User u = new User();
            u.setUsername(username);
            u.setFullName(fullName);
            u.setPasswordHash(passwordEncoder.encode(rawPassword));
            u.setRole(role);
            u.setEnabled(enabled);
            u.setLocked(locked);
            return userRepo.save(u);
        });
    }
}
