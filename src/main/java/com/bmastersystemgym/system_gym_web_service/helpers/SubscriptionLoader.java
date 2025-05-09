package com.bmastersystemgym.system_gym_web_service.helpers;

import com.bmastersystemgym.system_gym_web_service.modelo.Benefit;
import com.bmastersystemgym.system_gym_web_service.modelo.Membership;
import com.bmastersystemgym.system_gym_web_service.modelo.Subscription;
import com.bmastersystemgym.system_gym_web_service.modelo.User;
import com.bmastersystemgym.system_gym_web_service.modelo.utils.SubscriptionBundle;
import com.bmastersystemgym.system_gym_web_service.service.BenefitService;
import com.bmastersystemgym.system_gym_web_service.service.MembershipService;
import com.bmastersystemgym.system_gym_web_service.service.SubscriptionService;
import com.bmastersystemgym.system_gym_web_service.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class SubscriptionLoader {

    @Autowired
    private UserService userService;

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private MembershipService membershipService;

    @Autowired
    private BenefitService benefitService;

    @Transactional(readOnly = true)
    public Optional<SubscriptionBundle> loadActiveByUserId(Integer userId) {
        Optional<User> userOpt = userService.getUserById(userId);
        if (userOpt.isEmpty()) return Optional.empty();

        Optional<Subscription> subOpt = subscriptionService.findByUserId(userId);
        if (subOpt.isEmpty()) return Optional.empty();

        Subscription sub = subOpt.get();

        Membership membership = membershipService.getMembershipById(sub.getMembership().getId()).orElse(null);
        Benefit benefit = benefitService.findByMembershipId(membership).orElse(null);

        if (membership == null || benefit == null) return Optional.empty();

        // 👇 Forzar carga para evitar LazyInitializationException
        membership.getName();
        benefit.getMembership().getName();

        return Optional.of(new SubscriptionBundle(userOpt.get(), sub, membership, benefit));
    }


    @Override
    public String toString() {
        return "SubscriptionLoader{" +
                "userService=" + userService +
                ", subscriptionService=" + subscriptionService +
                ", membershipService=" + membershipService +
                ", benefitService=" + benefitService +
                '}';
    }
}

