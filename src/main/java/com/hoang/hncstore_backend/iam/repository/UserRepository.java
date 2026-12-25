package com.hoang.hncstore_backend.iam.repository;

import com.hoang.hncstore_backend.iam.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByEmail(String email);

    Optional<User> findByPhoneNumber(String phoneNumber);

    Optional<User> findByEmail(String email);

    boolean existsByUsernameIgnoreCase(String username);

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
