package com.bmastersystemgym.system_gym_web_service.context;

import com.bmastersystemgym.system_gym_web_service.modelo.Benefit;
import com.bmastersystemgym.system_gym_web_service.modelo.Membership;
import com.bmastersystemgym.system_gym_web_service.modelo.Subscription;
import com.bmastersystemgym.system_gym_web_service.modelo.User;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionContext {
    private Integer userId;
    private Integer membershipId;
    private Integer benefitId;

    private User user;
    private Membership membership;
    private Benefit benefit;
    private Subscription subscription;

    public void resetContext() {
        this.userId = null;
        this.membershipId = null;
        this.benefitId = null;
        this.user = null;
        this.membership = null;
        this.benefit = null;
        this.subscription = null;
    }

    // Getters y setters omitidos aquí por brevedad

    public Integer getBenefitId() {
        return benefitId;
    }

    public void setBenefitId(Integer benefitId) {
        this.benefitId = benefitId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Subscription getSubscription() {
        return subscription;
    }

    public void setSubscription(Subscription subscription) {
        this.subscription = subscription;
    }

    public Membership getMembership() {
        return membership;
    }

    public void setMembership(Membership membership) {
        this.membership = membership;
    }

    public Benefit getBenefit() {
        return benefit;
    }

    public void setBenefit(Benefit benefit) {
        this.benefit = benefit;
    }

    // Getters y Setters
    public Integer getUserId() {
        return userId;
    }
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    public Integer getMembershipId() {
        return membershipId;
    }
    public void setMembershipId(Integer membershipId) {
        this.membershipId = membershipId;
    }

    @Override
    public String toString() {
        return "SubscriptionContext{" +
                "userId=" + userId +
                ", membershipId=" + membershipId +
                ", benefitId=" + benefitId +
                ", user=" + user +
                ", membership=" + membership +
                ", benefit=" + benefit +
                '}';
    }
}
