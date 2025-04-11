package com.bmastersystemgym.system_gym_web_service.repository;

import com.bmastersystemgym.system_gym_web_service.modelo.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Payment Repository
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {
}
