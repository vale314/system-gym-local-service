package com.bmastersystemgym.system_gym_web_service.repository;

import com.bmastersystemgym.system_gym_web_service.modelo.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SubcriptionRepository extends JpaRepository <Subscription, Integer> {
    Optional<Subscription> findByUserId(Integer userId);

    Optional<Subscription> findTopByUserIdAndIsActiveTrue(Integer userId);

    Optional<Subscription> findFirstByUserIdAndIsActiveTrueAndEndDateAfterOrderByEndDateDesc(Integer userId, LocalDate currentDate);

    // Suscripción activa
    Optional<Subscription> findFirstByUserIdAndIsActiveTrue(Integer userId);

    // Última suscripción (incluso si no está activa), ordenada por fecha de finalización descendente
    Optional<Subscription> findTopByUserIdOrderByEndDateDesc(Integer userId);

    Optional<Subscription> findTopByUserIdAndIsActiveTrueAndIsDeletedFalse(Integer userId);

    Optional<Subscription> findFirstByUserIdAndIsActiveTrueAndIsDeletedFalseAndEndDateAfterOrderByEndDateDesc(Integer userId, LocalDate date);

    Optional<Subscription> findTopByUserIdAndIsDeletedFalseOrderByEndDateDesc(Integer userId);

    List<Subscription> findAllByIsDeletedFalse();

}
