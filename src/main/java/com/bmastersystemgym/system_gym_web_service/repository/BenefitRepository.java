package com.bmastersystemgym.system_gym_web_service.repository;

import com.bmastersystemgym.system_gym_web_service.modelo.Benefit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BenefitRepository extends JpaRepository<Benefit, Integer> {
    Optional<Benefit> findByMembershipId(Integer membershipId);
}
