package com.heroku.chat.service;

import com.heroku.chat.dto.AuthDto;
import com.heroku.chat.entity.User;
import com.heroku.chat.exception.CustomException;
import com.heroku.chat.exception.ExceptionOm;
import com.heroku.chat.repository.UserRepository;
import com.heroku.chat.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authManager;

    public AuthDto.AuthResponse register(AuthDto.RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new CustomException(ExceptionOm.EMAIL_ALREADY_EXISTS);
        }
        if (userRepository.existsByDisplayName(req.getDisplayName())) {
            throw new CustomException(ExceptionOm.DISPLAY_NAME_ALREADY_EXISTS);
        }
        User user = User.builder()
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .displayName(req.getDisplayName())
                .build();
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getEmail());
        return new AuthDto.AuthResponse(token, user.getEmail(), user.getDisplayName());
    }

    public AuthDto.AuthResponse login(AuthDto.LoginRequest req) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));

        String token = jwtUtil.generateToken(req.getEmail());
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new CustomException(ExceptionOm.USER_NOT_FOUND));

        // Update online status
        user.setStatus(User.OnlineStatus.ONLINE);
        userRepository.save(user);

        return new AuthDto.AuthResponse(token, user.getEmail(), user.getDisplayName());
    }
}
