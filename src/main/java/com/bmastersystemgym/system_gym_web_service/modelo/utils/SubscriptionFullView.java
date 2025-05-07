package com.bmastersystemgym.system_gym_web_service.modelo.utils;


import com.bmastersystemgym.system_gym_web_service.modelo.Benefit;
import com.bmastersystemgym.system_gym_web_service.modelo.Membership;
import com.bmastersystemgym.system_gym_web_service.modelo.Subscription;
import com.bmastersystemgym.system_gym_web_service.modelo.User;

public class SubscriptionFullView {
    private Subscription subscription;
    private User user;
    private Membership membership;
    private Benefit benefit;

    public SubscriptionFullView(Subscription subscription, User user, Membership membership, Benefit benefit) {
        this.subscription = subscription;
        this.user = user;
        this.membership = membership;
        this.benefit = benefit;
    }

    public Subscription getSubscription() {
        return subscription;
    }

    public User getUser() {
        return user;
    }

    public Membership getMembership() {
        return membership;
    }

    public Benefit getBenefit() {
        return benefit;
    }

    public void setSubscription(Subscription subscription) {
        this.subscription = subscription;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setMembership(Membership membership) {
        this.membership = membership;
    }

    public void setBenefit(Benefit benefit) {
        this.benefit = benefit;
    }
}

