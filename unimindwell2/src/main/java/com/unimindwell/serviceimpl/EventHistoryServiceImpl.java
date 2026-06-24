package com.unimindwell.serviceimpl;

import com.unimindwell.dao.EventHistoryDAO;
import com.unimindwell.entity.EventHistory;
import com.unimindwell.service.EventHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventHistoryServiceImpl implements EventHistoryService {

    @Autowired
    private EventHistoryDAO eventHistoryDAO;

    @Override
    public void save(EventHistory eventHistory) {

        eventHistoryDAO.save(eventHistory);

    }

    @Override
    public List<EventHistory> findByUserId(Long userId) {

        return eventHistoryDAO.findByUserId(userId);

    }
}