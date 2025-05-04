package com.bmastersystemgym.system_gym_web_service.service;

import com.bmastersystemgym.system_gym_web_service.modelo.Subscription;
import com.bmastersystemgym.system_gym_web_service.repository.SubcriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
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
        return subscriptionRepository.findAllByIsDeletedFalse()
                .stream()
                .map(this::verifyAndUpdateSubscriptionStatus)
                .collect(Collectors.toList());
    }


    @Override
    public Optional<Subscription> getSubscriptionById(Integer id) {
        if (id == null) return Optional.empty();

        Optional<Subscription> subscription = subscriptionRepository.findById(id);

        if (subscription.isPresent()) {
            Subscription sub = subscription.get();

            if (Boolean.TRUE.equals(sub.getDeleted())) return Optional.empty();

            Subscription verified = verifyAndUpdateSubscriptionStatus(sub);
            if (verified.getActive()) return Optional.of(verified);
        }

        return Optional.empty();
    }



    public Subscription verifyAndUpdateSubscriptionStatus(Subscription subscription) {
        if (subscription == null || subscription.getDeleted()) {
            return subscription; // No se valida si está eliminada o nula
        }

        // Solo se considera para actualizar si fue confirmada con pago
        if (!subscription.isPaymentConfirmed()) {
            return subscription; // No hacemos nada hasta que se pague
        }

        LocalDate today = LocalDate.now();
        boolean changed = false;

        // Si la suscripción está activa pero venció → desactivarla
        if (subscription.getActive() && subscription.getEndDate().isBefore(today)) {
            subscription.setActive(false);
            changed = true;
        }

        // Si está desactivada, pero aún no vence → activarla (caso cuando se pagó pero no se había activado)
        if (!subscription.getActive() && !subscription.getEndDate().isBefore(today)) {
            subscription.setActive(true);
            changed = true;
        }

        // Solo guardamos si hubo un cambio
        return changed ? subscriptionRepository.save(subscription) : subscription;
    }



    @Override
    public Optional<Subscription> findByUserId(Integer id) {
        LocalDate today = LocalDate.now();

        // Buscar suscripción activa (no vencida), y no eliminada
        Optional<Subscription> activeSubscription = subscriptionRepository
                .findFirstByUserIdAndIsActiveTrueAndIsDeletedFalseAndEndDateAfterOrderByEndDateDesc(id, today);

        if (activeSubscription.isPresent()) {
            Subscription verified = verifyAndUpdateSubscriptionStatus(activeSubscription.get());
            return Optional.of(verified);
        }

        // Buscar la última suscripción (aunque esté vencida), que no esté eliminada
        Optional<Subscription> lastSubscription = subscriptionRepository
                .findTopByUserIdAndIsDeletedFalseOrderByEndDateDesc(id);

        if (lastSubscription.isPresent()) {
            Subscription verified = verifyAndUpdateSubscriptionStatus(lastSubscription.get());
            return Optional.of(verified);
        }

        return Optional.empty();
    }


    @Override
    public Subscription saveSubscription(Subscription subscription) {
        Subscription verified = verifyAndUpdateSubscriptionStatus(subscription);
        return subscriptionRepository.save(verified);
    }


    @Override
    public boolean deleteSubscription(Integer userId) {
        Optional<Subscription> optional = getSubscriptionById(userId);

        System.out.println(optional.toString());

        if (optional.isPresent()) {
            Subscription sub = optional.get();

            // Verifica vencimiento antes de marcar eliminación
            sub = verifyAndUpdateSubscriptionStatus(sub);

            sub.setDeleted(true);     // eliminación lógica real
            subscriptionRepository.save(sub);

        }
        return false;
    }



    @Override
    public boolean existsById(Integer id) {
        Optional<Subscription> optional = subscriptionRepository.findById(id);

        if (optional.isPresent()) {
            Subscription subscription = optional.get();

            // Evitar verificar suscripciones eliminadas
            if (Boolean.TRUE.equals(subscription.getDeleted())) return false;

            Subscription verified = verifyAndUpdateSubscriptionStatus(subscription);
            return verified.getActive(); // Solo considerar si está activa
        }

        return false;
    }


}
