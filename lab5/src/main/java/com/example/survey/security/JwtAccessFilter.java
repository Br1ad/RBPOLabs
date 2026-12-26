package com.example.survey.security;

import com.example.survey.token.InvalidTokenException;
import com.example.survey.token.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Не @Component: фильтр должен работать только внутри цепочки Spring Security
public class JwtAccessFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final UserDetailsService users;
    private final AuthenticationEntryPoint entryPoint;

    public JwtAccessFilter(JwtService jwt, UserDetailsService users, AuthenticationEntryPoint entryPoint) {
        this.jwt = jwt;
        this.users = users;
        this.entryPoint = entryPoint;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest req) {
        return req.getServletPath().startsWith("/auth/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                UserDetails user = users.loadUserByUsername(jwt.validateAccess(header.substring(7)));
                if (!user.isEnabled() || !user.isAccountNonLocked()) {
                    throw new BadCredentialsException("Account is not available");
                }
                SecurityContext context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(
                    UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities()));
                SecurityContextHolder.setContext(context);
            } catch (InvalidTokenException | AuthenticationException e) {
                SecurityContextHolder.clearContext();
                entryPoint.commence(req, res, new BadCredentialsException("Invalid access token"));
                return;
            }
        }
        chain.doFilter(req, res);
    }
}
