package com.bmastersystemgym.system_gym_web_service.service;

import com.bmastersystemgym.system_gym_web_service.modelo.Benefit;
import com.bmastersystemgym.system_gym_web_service.modelo.Membership;

import java.util.List;
import java.util.Optional;

public interface BenefitService {
    List<Benefit> getAllBenefits();

    Optional<Benefit> getBenefitById(Integer id);

    Benefit saveBenefit(Benefit benefit);

    void deleteBenefit(Integer id);

    Optional<Benefit> findByMembershipId(Membership membership);
}
