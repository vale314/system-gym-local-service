package com.bmastersystemgym.system_gym_web_service.service;

import com.bmastersystemgym.system_gym_web_service.modelo.Subscription;

import java.util.List;
import java.util.Optional;

public interface SubscriptionService {
    List<Subscription> getAllSubscriptions();

    Optional<Subscription> getSubscriptionById(Integer id);

    Optional<Subscription> findByUserId(Integer userId);

    Subscription saveSubscription(Subscription subscription);

    boolean deleteSubscription(Integer id);

    boolean existsById(Integer id);

}
