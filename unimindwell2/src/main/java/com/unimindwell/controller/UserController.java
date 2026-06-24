package com.unimindwell.controller;

import com.unimindwell.entity.User;
import com.unimindwell.service.UserService;
import com.unimindwell.util.ProfilePictureUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/register")
    public String showRegisterForm(Model model) {

        model.addAttribute("user", new User());

        return "register";

    }

    @PostMapping("/register")
    public String register(@ModelAttribute User user,
                           @RequestParam(value = "profilePictureFile", required = false) MultipartFile profilePictureFile,
                           HttpServletRequest request,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        String plainPassword = user.getPassword();
        if (profilePictureFile != null && !profilePictureFile.isEmpty()) {
            try {
                user.setProfilePicture(ProfilePictureUtil.saveProfilePicture(profilePictureFile, request.getServletContext()));
            } catch (Exception e) {
                model.addAttribute("errorMessage", "Failed to upload profile picture");
                model.addAttribute("user", user);
                return "register";
            }
        }
        try {
            userService.register(user);
            // pass the plaintext password as a flash attribute for one-time display
            redirectAttributes.addFlashAttribute("plainPassword", plainPassword);
            redirectAttributes.addFlashAttribute("username", user.getUsername());
            return "redirect:/users/register-success";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("user", user);
            return "register";
        }

    }

    @GetMapping("/register-success")
    public String registerSuccess() {
        return "register-success";
    }
}