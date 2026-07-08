package com.example.baccarat.service;

import com.example.baccarat.entity.User;
import com.example.baccarat.repository.UserRepository;
import com.example.baccarat.util.PasswordValidator;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final MessageSource messageSource;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository, MessageSource messageSource) {
        this.userRepository = userRepository;
        this.messageSource = messageSource;
    }

    public User register(String username, String password) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(msg("error.username.empty"));
        }
        if (!PasswordValidator.isValid(password)) {
            throw new IllegalArgumentException(msg("error.password.format"));
        }
        if (userRepository.existsByUsername(username.trim())) {
            throw new IllegalArgumentException(msg("error.username.exists"));
        }
        User user = new User(username.trim(), passwordEncoder.encode(password));
        return userRepository.save(user);
    }

    public User login(String username, String password) {
        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new IllegalArgumentException(msg("error.login.failed")));
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException(msg("error.login.failed"));
        }
        return user;
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(msg("error.user.notfound")));
    }

    private String msg(String key, Object... args) {
        return messageSource.getMessage(key, args, LocaleContextHolder.getLocale());
    }
}
