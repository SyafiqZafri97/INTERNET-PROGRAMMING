package com.unimindwell.controller;

import com.unimindwell.entity.User;
import com.unimindwell.service.EventHistoryService;
import com.unimindwell.service.UserService;
import com.unimindwell.util.ProfilePictureUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/counsellor")
public class CounsellorController {

    @Autowired
    private UserService userService;

    @Autowired
    private EventHistoryService eventHistoryService;

    @GetMapping("/dashboard")
    public String dashboard() {

        return "counsellor/dashboard";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session,
                          Model model) {

        User user = (User) session.getAttribute("loggedUser");

        model.addAttribute("user", user);

        return "counsellor/profile";
    }

    @PostMapping("/update")
    public String update(@ModelAttribute User user,
                         @RequestParam(value = "profilePictureFile", required = false) MultipartFile profilePictureFile,
                         HttpServletRequest request,
                         HttpSession session) {

        User sessionUser = (User) session.getAttribute("loggedUser");
        if (sessionUser == null) {
            return "redirect:/login";
        }

        user.setUserId(sessionUser.getUserId());
        user.setUsername(sessionUser.getUsername());
        user.setRole(sessionUser.getRole());
        user.setStatus(sessionUser.getStatus());
        user.setEmailVerified(sessionUser.getEmailVerified());

        String profilePicture = sessionUser.getProfilePicture();
        if (profilePictureFile != null && !profilePictureFile.isEmpty()) {
            try {
                profilePicture = ProfilePictureUtil.saveProfilePicture(profilePictureFile, request.getServletContext());
            } catch (Exception ignored) {
                // preserve existing picture on upload failure
            }
        }
        user.setProfilePicture(profilePicture);

        userService.update(user);

        session.setAttribute("loggedUser", userService.findById(user.getUserId()));

        return "redirect:/counsellor/profile";
    }

    @GetMapping("/event-history")
    public String eventHistory(HttpSession session,
                               Model model) {

        User user = (User) session.getAttribute("loggedUser");

        model.addAttribute("histories",
                eventHistoryService.findByUserId(user.getUserId()));

        return "counsellor/event-history";
    }

    @GetMapping("/delete-account")
    public String deleteAccount(HttpSession session) {

        User user = (User) session.getAttribute("loggedUser");

        userService.delete(user.getUserId());

        session.invalidate();

        return "redirect:/login";
    }

}