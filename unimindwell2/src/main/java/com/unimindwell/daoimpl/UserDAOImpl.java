package com.unimindwell.daoimpl;

import com.unimindwell.dao.UserDAO;
import com.unimindwell.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.Statement;

import java.util.List;

@Repository
public class UserDAOImpl implements UserDAO {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void save(User user) {
                String sql = """
                                INSERT INTO users
                                (username,password,email,full_name,
                                phone_number,profile_picture,role,status,email_verified)
                                VALUES(?,?,?,?,?,?,?,?,?)
                                """;

                KeyHolder keyHolder = new GeneratedKeyHolder();

                jdbcTemplate.update(connection -> {
                        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                        ps.setString(1, user.getUsername());
                        ps.setString(2, user.getPassword());
                        ps.setString(3, user.getEmail());
                        ps.setString(4, user.getFullName());
                        ps.setString(5, user.getPhoneNumber());
                        ps.setString(6, user.getProfilePicture());
                        ps.setString(7, user.getRole());
                        ps.setString(8, user.getStatus());
                        ps.setBoolean(9, user.getEmailVerified());
                        return ps;
                }, keyHolder);

                Number key = keyHolder.getKey();
                if (key != null) {
                        user.setUserId(key.longValue());
                }

    }

    @Override
    public void update(User user) {

        String sql = """
                UPDATE users
                SET username=?, email=?, full_name=?, phone_number=?, profile_picture=?, role=?, status=?, email_verified=?
                WHERE user_id=?
                """;

        jdbcTemplate.update(sql,
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getPhoneNumber(),
                user.getProfilePicture(),
                user.getRole(),
                user.getStatus(),
                user.getEmailVerified(),
                user.getUserId());

    }

    @Override
    public void delete(Long userId) {
    
        String sql =
                "UPDATE users SET status='DELETED' WHERE user_id=?";
    
        jdbcTemplate.update(sql, userId);
    
    }

    @Override
    public User findById(Long userId) {

        String sql =
                "SELECT * FROM users WHERE user_id=?";

        List<User> users = jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(User.class),
                userId);

        return users.isEmpty() ? null : users.get(0);

    }

    @Override
    public User findByUsername(String username) {

        String sql =
                "SELECT * FROM users WHERE username=?";

        List<User> users = jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(User.class),
                username);

        return users.isEmpty() ? null : users.get(0);

    }

    @Override
    public User findByEmail(String email) {
                String sql = "SELECT * FROM users WHERE email=?";

                List<User> users = jdbcTemplate.query(
                                sql,
                                new BeanPropertyRowMapper<>(User.class),
                                email);

                return users.isEmpty() ? null : users.get(0);
    }

    @Override
    public List<User> findAll() {

        String sql = "SELECT * FROM users";

        return jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(User.class));

    }
}