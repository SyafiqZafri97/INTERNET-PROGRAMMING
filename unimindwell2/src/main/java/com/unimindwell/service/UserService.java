package com.unimindwell.service;

import com.unimindwell.entity.User;
import java.util.List;

public interface UserService {

    void register(User user);

    User login(String username, String password);

    void logout(Long userId);

    void update(User user);

    void delete(Long userId);

    User findById(Long userId);

    List<User> findAll();

}