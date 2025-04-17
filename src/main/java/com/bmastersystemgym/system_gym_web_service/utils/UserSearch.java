package com.bmastersystemgym.system_gym_web_service.utils;

import com.bmastersystemgym.system_gym_web_service.modelo.User;
import com.bmastersystemgym.system_gym_web_service.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UserSearch {

    private final UserService userService;
    private static final Logger logger = LoggerFactory.getLogger(UserSearch.class);

    public UserSearch(UserService userService) {
        this.userService = userService;
    }

    public Optional<User> searchById(Integer id) {
        try {
            return userService.getUserById(id);
        } catch (Exception e) {
            logger.error("Error al buscar usuario por ID: {}", id, e);
            return Optional.empty();
        }
    }

    public Optional<User> searchByPhone(String phone) {
        try {
            return userService.findTopByPhone(phone);
        } catch (Exception e) {
            logger.error("Error al buscar usuario por teléfono: {}", phone, e);
            return Optional.empty();
        }
    }
}
