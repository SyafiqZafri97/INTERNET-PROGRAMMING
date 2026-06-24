package com.unimindwell.controller;

import com.unimindwell.entity.User;
import com.unimindwell.service.EventHistoryService;
import com.unimindwell.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/history")
public class EventHistoryController {

    @Autowired
    private EventHistoryService eventHistoryService;

    @GetMapping
    public String history(HttpSession session,
                          Model model) {

        User user =
                (User) session.getAttribute("loggedUser");

        model.addAttribute(
                "histories",
                eventHistoryService.findByUserId(
                        user.getUserId()));

        return "event-history";

    }

}