package com.bmastersystemgym.system_gym_web_service.repository;

import com.bmastersystemgym.system_gym_web_service.modelo.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// User Repository
@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByPhone(String phone);
    Optional<User> findTopByPhone(String email);
    Optional<User> findByEmail(String email);

}
