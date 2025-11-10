package com.uptc.scrsds.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uptc.scrsds.core.domain.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsernameAndActiveTrue(String username);
    boolean existsByUsername(String username);
}


