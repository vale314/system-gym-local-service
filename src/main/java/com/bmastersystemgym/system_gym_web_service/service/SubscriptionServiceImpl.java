package com.bmastersystemgym.system_gym_web_service.service;

import com.bmastersystemgym.system_gym_web_service.modelo.Subscription;
import com.bmastersystemgym.system_gym_web_service.repository.SubcriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    @Autowired
    private final SubcriptionRepository subscriptionRepository;

    public SubscriptionServiceImpl(SubcriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    public List<Subscription> getAllSubscriptions() {
        return subscriptionRepository.findAll();
//        if (!subscriptionRepository.findAll().isEmpty()) {
//            return subscriptionRepository.findAll().
//                    stream().
//                    filter((Subscription::getActive)).collect(Collectors.toList());
//        }
//        return Collections.emptyList();

    }

    @Override
    public Optional<Subscription> getSubscriptionById(Integer id) {
        Optional<Subscription> subscription = subscriptionRepository.findById(id);
        if(subscription.isPresent() && subscription.get().getActive())
            return subscription;
        return Optional.empty();
    }

    @Override
    public Optional<Subscription> findByUserId(Integer id) {
        Optional<Subscription> subscription = subscriptionRepository.findByUserId(id);
        if(subscription.isPresent() && subscription.get().getActive())
            return subscription;
        return Optional.empty();
    }

    @Override
    public Subscription saveSubscription(Subscription subscription) {
        return subscriptionRepository.save(subscription);
    }

    @Override
    public void deleteSubscription(Integer id) {
        subscriptionRepository.findTopByUserIdAndIsActiveTrue(id)
                .ifPresent(sub -> {
                    sub.setActive(false);
                    subscriptionRepository.save(sub);
                });
    }

    @Override
    public boolean existsById(Integer id) {
        return subscriptionRepository.existsById(id);
    }

}
