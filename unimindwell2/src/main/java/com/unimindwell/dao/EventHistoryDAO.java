package com.unimindwell.dao;

import com.unimindwell.entity.EventHistory;
import java.util.List;

public interface EventHistoryDAO {

    void save(EventHistory eventHistory);

    List<EventHistory> findByUserId(Long userId);

}