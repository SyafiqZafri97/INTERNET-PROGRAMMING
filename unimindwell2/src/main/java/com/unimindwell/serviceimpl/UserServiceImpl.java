package com.unimindwell.serviceimpl;

import com.unimindwell.dao.UserDAO;
import com.unimindwell.entity.User;
import com.unimindwell.service.UserService;

import com.unimindwell.entity.EventHistory;
import com.unimindwell.service.EventHistoryService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserDAO userDAO;
    
    @Autowired
    private EventHistoryService eventHistoryService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void register(User user) {

        // basic validation
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }

        if (userDAO.findByUsername(user.getUsername()) != null) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (user.getEmail() != null && userDAO.findByEmail(user.getEmail()) != null) {
            throw new IllegalArgumentException("Email already registered");
        }

        user.setStatus("ACTIVE");
        user.setEmailVerified(true);

        // Hash password before saving
        if (user.getPassword() != null) {
            String hashed = passwordEncoder.encode(user.getPassword());
            user.setPassword(hashed);
        }

        userDAO.save(user);

        if (eventHistoryService != null) {

            EventHistory history = new EventHistory();

            history.setUserId(user.getUserId());
            history.setEventType("REGISTER");
            history.setDescription("User registered successfully");

            eventHistoryService.save(history);

        }
    }

    @Override
    public User login(String username, String password) {

        User user = userDAO.findByUsername(username);

        if (user != null &&
            user.getStatus().equals("ACTIVE") &&
            password != null &&
            passwordEncoder.matches(password, user.getPassword())) {

            EventHistory history = new EventHistory();

            history.setUserId(user.getUserId());
            history.setEventType("LOGIN");
            history.setDescription("User login successfully");

            eventHistoryService.save(history);

            return user;
        }

        return null;
    }

    @Override
    public void logout(Long userId) {

        EventHistory history = new EventHistory();

        history.setUserId(userId);
        history.setEventType("LOGOUT");
        history.setDescription("User logout");

        eventHistoryService.save(history);

    }

    @Override
    public void update(User user) {
    
        userDAO.update(user);
    
        EventHistory history = new EventHistory();
    
        history.setUserId(user.getUserId());
        history.setEventType("UPDATE_ACCOUNT");
        history.setDescription("Account updated");
    
        eventHistoryService.save(history);
    
    }

    @Override
    public void delete(Long userId) {
    
        userDAO.delete(userId);
    
        EventHistory history = new EventHistory();
    
        history.setUserId(userId);
        history.setEventType("DELETE_ACCOUNT");
        history.setDescription("Account deleted");
    
        eventHistoryService.save(history);
    
    }

    @Override
    public User findById(Long userId) {

        return userDAO.findById(userId);

    }

    @Override
    public List<User> findAll() {

        return userDAO.findAll();

    }



}