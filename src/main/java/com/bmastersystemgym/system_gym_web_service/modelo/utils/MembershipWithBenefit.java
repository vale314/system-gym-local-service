package com.bmastersystemgym.system_gym_web_service.modelo.utils;

import com.bmastersystemgym.system_gym_web_service.modelo.Benefit;
import com.bmastersystemgym.system_gym_web_service.modelo.Membership;

public class MembershipWithBenefit {
    private Membership membership;
    private Benefit benefit;

    public MembershipWithBenefit(Membership membership, Benefit benefit) {
        this.membership = membership;
        this.benefit = benefit;
    }

    public Membership getMembership() {
        return membership;
    }

    public Benefit getBenefit() {
        return benefit;
    }
}
