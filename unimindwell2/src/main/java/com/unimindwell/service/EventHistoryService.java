package com.unimindwell.service;

import com.unimindwell.entity.EventHistory;
import java.util.List;

public interface EventHistoryService {

    void save(EventHistory eventHistory);

    List<EventHistory> findByUserId(Long userId);

}