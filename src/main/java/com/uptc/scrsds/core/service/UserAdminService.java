package com.uptc.scrsds.core.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uptc.scrsds.core.domain.User;
import com.uptc.scrsds.core.dto.UserDtos;
import com.uptc.scrsds.core.repository.UserRepository;

import java.util.List;

@Service
public class UserAdminService {
    private static final Logger logger = LoggerFactory.getLogger(UserAdminService.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAdminService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> listar() { return userRepository.findAll(); }

    @Transactional
    public User crear(UserDtos.CreateUserRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) { throw new IllegalArgumentException("Usuario ya existe"); }
        User u = new User();
        u.setUsername(req.getUsername());
        u.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        u.setRole(req.getRole());
        u.setActive(true);
        User saved = userRepository.save(u);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String actor = auth != null ? auth.getName() : "system";
        logger.info("Usuario {} creó usuario {} con rol {}", actor, saved.getUsername(), saved.getRole());
        return saved;
    }

    @Transactional
    public User cambiarPassword(Long id, String password) {
        User u = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        u.setPasswordHash(passwordEncoder.encode(password));
        return userRepository.save(u);
    }

    @Transactional
    public void desactivar(Long id) {
        User u = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        u.setActive(false);
        userRepository.save(u);
    }
}


