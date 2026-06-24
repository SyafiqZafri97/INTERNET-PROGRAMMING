package com.unimindwell.dao;

import com.unimindwell.entity.User;
import java.util.List;

public interface UserDAO {

    void save(User user);

    void update(User user);

    void delete(Long userId);

    User findById(Long userId);

    User findByUsername(String username);

    User findByEmail(String email);

    List<User> findAll();

}