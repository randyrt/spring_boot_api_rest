package com.dev.demo.Repository.User;

import com.dev.demo.Entity.User.UserEntity;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsername(String username);

    @EntityGraph(attributePaths = "profile")
    Optional<UserEntity> findWithProfileByUsername(String username);

    Optional<UserEntity> findByUsernameAndEmail(String username, String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
