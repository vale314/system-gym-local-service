package com.bmastersystemgym.system_gym_web_service.modelo.utils;

import com.bmastersystemgym.system_gym_web_service.modelo.Benefit;
import com.bmastersystemgym.system_gym_web_service.modelo.Membership;
import com.bmastersystemgym.system_gym_web_service.modelo.Subscription;
import com.bmastersystemgym.system_gym_web_service.modelo.User;

import java.util.Objects;

public class SubscriptionBundle {
    private final User user;
    private final Subscription subscription;
    private final Membership membership;
    private final Benefit benefit;

    public SubscriptionBundle(User user, Subscription subscription, Membership membership, Benefit benefit) {
        this.user = user;
        this.subscription = subscription;
        this.membership = membership;
        this.benefit = benefit;
    }

    // Getters


    public User getUser() {
        return user;
    }

    public Subscription getSubscription() {
        return subscription;
    }

    public Membership getMembership() {
        return membership;
    }

    public Benefit getBenefit() {
        return benefit;
    }

    @Override
    public String toString() {
        return "SubscriptionBundle{" +
                "user=" + user +
                ", subscription=" + subscription +
                ", membership=" + membership +
                ", benefit=" + benefit +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SubscriptionBundle that = (SubscriptionBundle) o;
        return Objects.equals(user, that.user) && Objects.equals(subscription, that.subscription) && Objects.equals(membership, that.membership) && Objects.equals(benefit, that.benefit);
    }

    @Override
    public int hashCode() {
        return Objects.hash(user, subscription, membership, benefit);
    }
}

