package com.bmastersystemgym.system_gym_web_service.repository;

import com.bmastersystemgym.system_gym_web_service.modelo.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// Payment Repository
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {

    Optional<Payment> findTopByUserMembership_IdOrderByPaymentDateDesc(Integer userMembershipId);

    List<Payment> findByUserMembership_Id(Integer userMembershipId);

}
