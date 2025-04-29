package com.bmastersystemgym.system_gym_web_service.service;

import com.bmastersystemgym.system_gym_web_service.modelo.Benefit;
import com.bmastersystemgym.system_gym_web_service.modelo.Membership;
import com.bmastersystemgym.system_gym_web_service.modelo.utils.MembershipWithBenefit;

import java.util.List;
import java.util.Optional;

public interface MembershipService {
    List<Membership> getAllMemberships();

    List<MembershipWithBenefit> getAllMembershipsWithBenefit();

    Optional<Membership> getMembershipById(Integer id);

    Membership saveMembership(Membership membership);

    void deleteMembership(Integer id);

    Membership saveMembershipWithBenefit(Membership membership, Benefit benefit);

}
