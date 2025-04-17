package com.bmastersystemgym.system_gym_web_service.service;

import com.bmastersystemgym.system_gym_web_service.modelo.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    List<User> getAllUsers();

    Optional<User> getUserById(Integer id);

    Boolean existsById(Integer id);

    User saveUser(User user);

    void deleteUser(Integer id);

    Optional<User> getUserByPhone(String number);

    Optional<User> findTopByPhone(String number);

    boolean isEmailInUse(String email, Integer excludeUserId);

    boolean isEmailInUse(String email);
}
