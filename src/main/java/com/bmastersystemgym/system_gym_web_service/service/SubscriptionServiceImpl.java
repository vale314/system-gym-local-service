package com.bmastersystemgym.system_gym_web_service.service;

import com.bmastersystemgym.system_gym_web_service.modelo.Benefit;
import com.bmastersystemgym.system_gym_web_service.modelo.Membership;
import com.bmastersystemgym.system_gym_web_service.modelo.Subscription;
import com.bmastersystemgym.system_gym_web_service.modelo.User;
import com.bmastersystemgym.system_gym_web_service.modelo.utils.SubscriptionFullView;
import com.bmastersystemgym.system_gym_web_service.repository.SubcriptionRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    @Autowired
    private final SubcriptionRepository subscriptionRepository;

    @PersistenceContext
    private EntityManager entityManager;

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

    @Override
    public List<SubscriptionFullView> getAllFullSubscriptions() {
        String sql = "SELECT " +
                "s.user_membership_id, s.start_date, s.end_date, s.is_active, s.is_deleted, s.is_payment_confirmed, " +
                "u.user_id, u.name, u.email, u.phone, u.registration_date, " +
                "m.membership_id, m.name, m.last_update_date, m.price, m.duration_days, " +
                "b.access_to_discounted_products, b.free_classes, b.access_to_premium_area, b.notes " +
                "FROM user_membership s " +
                "INNER JOIN user_gym u ON s.user_id = u.user_id " +
                "INNER JOIN membership m ON s.membership_id = m.membership_id " +
                "INNER JOIN benefit b ON m.membership_id = b.membership_id " +
                "WHERE s.is_deleted = false AND m.is_active = true";

        Query query = entityManager.createNativeQuery(sql);
        List<Object[]> results = query.getResultList();

        List<SubscriptionFullView> fullViews = new ArrayList<>();

        for (Object[] row : results) {
            // Suscripción
            Subscription subscription = new Subscription();
            subscription.setId(((Number) row[0]).intValue());
            subscription.setStartDate(row[1] != null ? ((Date) row[1]).toLocalDate() : null);
            subscription.setEndDate(row[2] != null ? ((Date) row[2]).toLocalDate() : null);
            subscription.setActive((Boolean) row[3]);
            subscription.setDeleted((Boolean) row[4]);
            subscription.setPaymentConfirmed((Boolean) row[5]);

            // Usuario
            User user = new User();
            user.setId(((Number) row[6]).intValue());
            user.setName((String) row[7]);
            user.setEmail((String) row[8]);
            user.setPhone((String) row[9]);
            user.setRegistrationDate((Timestamp) row[10]);

            // Membresía
            Membership membership = new Membership();
            membership.setId(((Number) row[11]).intValue());
            membership.setName((String) row[12]);
            membership.setLastUpdateDate(((Timestamp) row[13]).toLocalDateTime());
            membership.setPrice(((Number) row[14]).doubleValue());
            membership.setDurationDays(((Number) row[15]).intValue());

            // Beneficio
            Benefit benefit = new Benefit();
            benefit.setAccessToDiscountedProducts((Boolean) row[16]);
            benefit.setFreeClasses(((Number) row[17]).intValue());
            benefit.setAccessToPremiumArea((Boolean) row[18]);
            benefit.setNotes((String) row[19]);

            fullViews.add(new SubscriptionFullView(subscription, user, membership, benefit));
        }

        return fullViews;
    }



    @Override
    public Subscription verifyAndUpdateSubscriptionStatus(Subscription subscription) {
        if (subscription == null || subscription.getDeleted()) {
            return subscription;
        }

        LocalDate today = LocalDate.now();
        LocalDate endDate = subscription.getEndDate();
        boolean changed = false;

        if (endDate == null) {
            // No tiene fecha de vencimiento → no puede estar activa ni confirmada
            if (subscription.getActive() || Boolean.TRUE.equals(subscription.isPaymentConfirmed())) {
                subscription.setActive(false);
                subscription.setPaymentConfirmed(false);
                changed = true;
            }
        } else {
            if (endDate.isBefore(today)) {
                // 🔴 Ya venció → desactivar
                if (subscription.getActive()) {
                    subscription.setActive(false);
                    changed = true;
                }

                if (Boolean.TRUE.equals(subscription.isPaymentConfirmed())) {
                    subscription.setPaymentConfirmed(false);
                    changed = true;
                }

            } else {
                // 🟢 Aún vigente → asegurarse de que esté activa y confirmada
                if (!subscription.getActive()) {
                    subscription.setActive(true);
                    changed = true;
                }

                if (!Boolean.TRUE.equals(subscription.isPaymentConfirmed())) {
                    subscription.setPaymentConfirmed(true);
                    changed = true;
                }
            }
        }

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
