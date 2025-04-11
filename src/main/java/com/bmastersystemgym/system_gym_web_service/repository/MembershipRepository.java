package com.bmastersystemgym.system_gym_web_service.repository;

import com.bmastersystemgym.system_gym_web_service.modelo.Membership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Membership Repository
@Repository
public interface MembershipRepository extends JpaRepository<Membership, Integer> {
}
