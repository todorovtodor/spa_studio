package com.spawellness.repository;

import com.spawellness.enums.Role;
import com.spawellness.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    List<User> findAll();

    Optional<User> findById(Long id);

    List<User> findByRole(Role role);
}
