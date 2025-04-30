package com.bmastersystemgym.system_gym_web_service.repository;

import com.bmastersystemgym.system_gym_web_service.modelo.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubcriptionRepository extends JpaRepository <Subscription, Integer> {
    Optional<Subscription> findByUserId(Integer userId);

    Optional<Subscription> findTopByUserIdAndIsActiveTrue(Integer userId);
}
