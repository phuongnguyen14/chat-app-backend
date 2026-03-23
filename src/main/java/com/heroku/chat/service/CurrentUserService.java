package com.heroku.chat.service;

import com.heroku.chat.entity.User;
import com.heroku.chat.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Helper: resolve UUID của user đang đăng nhập từ JWT principal.
 * JwtAuthFilter đã đặt UserDetails vào SecurityContext với username = email.
 */
@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    public UUID resolveId(UserDetails principal) {
        return userRepository.findByEmail(principal.getUsername())
                .map(User::getId)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found: " + principal.getUsername()));
    }

    public User resolveUser(UserDetails principal) {
        return userRepository.findByEmail(principal.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found: " + principal.getUsername()));
    }
}
