package com.example.survey.security;

import com.example.survey.repo.UserRepo;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class DbUserDetailsService implements UserDetailsService {
    private final UserRepo users;

    public DbUserDetailsService(UserRepo users) { this.users = users; }

    @Override
    public UserDetails loadUserByUsername(String username) {
        return users.findByUsernameIgnoreCase(username)
            .filter(u -> u.getPasswordHash() != null)
            .map(AppPrincipal::new)
            .orElseThrow(() -> new UsernameNotFoundException("Bad credentials"));
    }
}
