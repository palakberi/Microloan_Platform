package com.microloan_platform.microloan_platform.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.microloan_platform.microloan_platform.entity.User;
import com.microloan_platform.microloan_platform.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private  UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public Optional<User> findById(String id) {
        return userRepository.findById(id);
    }
    

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User register(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setKycVerified(false);
        return userRepository.save(user);
    }

    public Optional<User> authenticate(String email, String rawPassword) {
        Optional<User> u = userRepository.findByEmail(email);
        if (u.isPresent() && passwordEncoder.matches(rawPassword, u.get().getPassword())) {
            return u;
        }
        return Optional.empty();
    }
}
