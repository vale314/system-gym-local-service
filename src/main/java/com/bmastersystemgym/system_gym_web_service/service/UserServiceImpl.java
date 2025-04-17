package com.bmastersystemgym.system_gym_web_service.service;
import java.util.List;
import java.util.Optional;

import com.bmastersystemgym.system_gym_web_service.modelo.User;
import com.bmastersystemgym.system_gym_web_service.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public Optional<User> getUserById(Integer id) {
        return userRepository.findById(id);
    }

    @Override
    public Boolean existsById(Integer id) {
        return userRepository.findById(id).isPresent(); }

    @Override
    public User saveUser(User user) {
        return userRepository.save(user);
    }

    @Override
    public void deleteUser(Integer id) {
        userRepository.deleteById(id);
    }

    @Override
    public Optional<User> getUserByPhone(String number) {
        return userRepository.findByPhone(number);
    }

    @Override
    public Optional<User> findTopByPhone(String number) {
        return userRepository.findTopByPhone(number);
    }

    @Override
    public boolean isEmailInUse(String email, Integer excludeUserId) {
        Optional<User> existing = userRepository.findByEmail(email);
        return existing.isPresent() && !existing.get().getId().equals(excludeUserId);
    }

    @Override
    public boolean isEmailInUse(String email) {
        Optional<User> existing = userRepository.findByEmail(email);
        return existing.isPresent();
    }

}
