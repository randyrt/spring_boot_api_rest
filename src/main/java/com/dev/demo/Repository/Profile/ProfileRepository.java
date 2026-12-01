package com.dev.demo.Repository.Profile;

import com.dev.demo.Entity.Profile.ProfileEntity;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<ProfileEntity, Long> {
    Optional<ProfileEntity> findByUserId(Long userId);
}
