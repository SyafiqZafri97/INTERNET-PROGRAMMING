package com.unimindwell.controller;

import com.unimindwell.entity.User;
import com.unimindwell.service.EventHistoryService;
import com.unimindwell.service.UserService;
import com.unimindwell.util.ProfilePictureUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private EventHistoryService eventHistoryService;

    @GetMapping("/dashboard")
    public String dashboard() {

        return "admin/dashboard";
    }

    @GetMapping("/profile")
    public String profile() {

        return "admin/profile";
    }

    @GetMapping("/users")
    public String userList(Model model) {

        model.addAttribute("users",
                userService.findAll());

        return "admin/user-list";
    }

    @GetMapping("/edit-user/{id}")
    public String editUser(@PathVariable("id") Long id,
                           Model model) {

        model.addAttribute("user",
                userService.findById(id));

        return "admin/edit-user";
    }

    @PostMapping("/update-user")
    public String updateUser(@ModelAttribute User user,
                             @RequestParam(value = "profilePictureFile", required = false) MultipartFile profilePictureFile,
                             HttpServletRequest request) {

        User existingUser = userService.findById(user.getUserId());
        if (existingUser == null) {
            return "redirect:/admin/users";
        }

        String profilePicture = existingUser.getProfilePicture();
        if (profilePictureFile != null && !profilePictureFile.isEmpty()) {
            try {
                profilePicture = ProfilePictureUtil.saveProfilePicture(profilePictureFile, request.getServletContext());
            } catch (Exception ignored) {
                // preserve existing picture on upload failure
            }
        }

        user.setProfilePicture(profilePicture);
        userService.update(user);

        return "redirect:/admin/users";
    }

    @GetMapping("/update-user")
    public String updateUserGet() {
        return "redirect:/admin/users";
    }

    @GetMapping("/delete-user/{id}")
    public String deleteUser(@PathVariable("id") Long id) {

        userService.delete(id);

        return "redirect:/admin/users";
    }

    @GetMapping("/activate-user/{id}")
    public String activateUser(@PathVariable("id") Long id) {

        User user = userService.findById(id);
        if (user != null) {
            user.setStatus("ACTIVE");
            user.setEmailVerified(true);
            userService.update(user);
        }

        return "redirect:/admin/users";
    }

    @GetMapping("/event-history/{id}")
    public String userEventHistory(@PathVariable("id") Long id,
                                   Model model) {

        model.addAttribute("histories",
                eventHistoryService.findByUserId(id));

        return "admin/event-history";
    }

}