package com.bmastersystemgym.system_gym_web_service.service;

import com.bmastersystemgym.system_gym_web_service.modelo.Subscription;
import com.bmastersystemgym.system_gym_web_service.repository.SubcriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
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
        return subscriptionRepository.findAll()
                .stream()
                .map(this::verifyAndUpdateSubscriptionStatus)
                .collect(Collectors.toList());
//        if (!subscriptionRepository.findAll().isEmpty()) {
//            return subscriptionRepository.findAll().
//                    stream().
//                    filter((Subscription::getActive)).collect(Collectors.toList());
//        }
//        return Collections.emptyList();
    }

    @Override
    public Optional<Subscription> getSubscriptionById(Integer id) {
        if(id == null) return Optional.empty();

        Optional<Subscription> subscription = subscriptionRepository.findById(id);

        if(subscription.isPresent()) {
            Subscription verified = verifyAndUpdateSubscriptionStatus(subscription.get());
            if (verified.getActive()) return Optional.of(verified);
        }

        return Optional.empty();
    }


    public Subscription verifyAndUpdateSubscriptionStatus(Subscription subscription) {
        if (subscription == null) return null;

        LocalDate today = LocalDate.now();

        if (subscription.getActive() && subscription.getEndDate().isBefore(today)) {
            subscription.setActive(false);
            return subscriptionRepository.save(subscription); // se actualiza a inactiva
        }

        return subscription;
    }


    //Devuelve la primera activa y no vencida, sino regresa la primera vencida y si no regresa empty
    @Override
    public Optional<Subscription> findByUserId(Integer id) {
        LocalDate today = LocalDate.now();

        // Buscar suscripción activa y no vencida
        Optional<Subscription> activeSubscription = subscriptionRepository
                .findFirstByUserIdAndIsActiveTrueAndEndDateAfterOrderByEndDateDesc(id, today);

        if (activeSubscription.isPresent()) {
            Subscription verified = verifyAndUpdateSubscriptionStatus(activeSubscription.get());
            return Optional.of(verified);
        }

        // Buscar la última suscripción (aunque esté inactiva o vencida)
        Optional<Subscription> lastSubscription = subscriptionRepository.findTopByUserIdOrderByEndDateDesc(id);

        if (lastSubscription.isPresent()) {
            Subscription verified = verifyAndUpdateSubscriptionStatus(lastSubscription.get());
            return Optional.of(verified);
        }

        // Si no hay ninguna suscripción
        return Optional.empty();
    }

    @Override
    public Subscription saveSubscription(Subscription subscription) {
        Subscription verified = verifyAndUpdateSubscriptionStatus(subscription);
        return subscriptionRepository.save(verified);
    }


    @Override
    public void deleteSubscription(Integer id) {
        Optional<Subscription> optional = subscriptionRepository.findTopByUserIdAndIsActiveTrue(id);

        if (optional.isPresent()) {
            Subscription sub = optional.get();
            // Verifica y actualiza si está vencida
            sub = verifyAndUpdateSubscriptionStatus(sub);

            // Si aún está activa después de la verificación, la marcamos como inactiva por eliminación lógica
            if (sub.getActive()) {
                sub.setActive(false);
                subscriptionRepository.save(sub);
            }
        }
    }


    @Override
    public boolean existsById(Integer id) {
        Optional<Subscription> optional = subscriptionRepository.findById(id);

        if (optional.isPresent()) {
            Subscription verified = verifyAndUpdateSubscriptionStatus(optional.get());
            return verified.getActive(); // Solo consideras existente si está activa
        }

        return false;
    }

}
