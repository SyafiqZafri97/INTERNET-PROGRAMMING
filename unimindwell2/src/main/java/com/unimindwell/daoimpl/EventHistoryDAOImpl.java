package com.unimindwell.daoimpl;

import com.unimindwell.dao.EventHistoryDAO;
import com.unimindwell.entity.EventHistory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.BeanPropertyRowMapper;

import java.util.List;

@Repository
public class EventHistoryDAOImpl implements EventHistoryDAO {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void save(EventHistory eventHistory) {

        String sql = """
                INSERT INTO event_history
                (user_id,event_type,description)
                VALUES (?,?,?)
                """;

        jdbcTemplate.update(sql,
                eventHistory.getUserId(),
                eventHistory.getEventType(),
                eventHistory.getDescription());

    }

    @Override
    public List<EventHistory> findByUserId(Long userId) {
    
        String sql = """
                SELECT *
                FROM event_history
                WHERE user_id=?
                ORDER BY event_time DESC
                """;
    
        return jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(EventHistory.class),
                userId);
        
    }
}