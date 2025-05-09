package com.bmastersystemgym.system_gym_web_service.service;

import com.bmastersystemgym.system_gym_web_service.modelo.Payment;

import java.util.List;
import java.util.Optional;

public interface PaymentService {
    List<Payment> getAllPayments();

    Optional<Payment> getPaymentById(Integer id);

    Payment savePayment(Payment payment);

    void deletePayment(Integer id);

    Optional<Payment> findLatestByUserMembershipId(Integer userMembershipId);

    List<Payment> findAllByUserMembershipId(Integer userMembershipId);
}
