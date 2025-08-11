package com.prepvault.service;

import com.prepvault.model.User;
import com.prepvault.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(String email, String rawPassword, String name) {
        String hash = encoder.encode(rawPassword);
        User u = User.builder().email(email).passwordHash(hash).name(name).build();
        return userRepository.save(u);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public boolean checkPassword(User user, String raw) {
        return encoder.matches(raw, user.getPasswordHash());
    }
}
