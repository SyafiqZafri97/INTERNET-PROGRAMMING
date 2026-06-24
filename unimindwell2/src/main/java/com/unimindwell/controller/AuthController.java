package com.unimindwell.controller;

import com.unimindwell.entity.User;
import com.unimindwell.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String showLoginPage() {

        return "login";

    }

    @PostMapping("/login")
    public String login(@RequestParam("username") String username,
                        @RequestParam("password") String password,
                        HttpSession session,
                        Model model) {
                        
        User user = userService.login(username, password);
                        
        if (user == null) {
        
            model.addAttribute("error",
                    "Invalid username or password");
        
            return "login";
        }
    
        session.setAttribute("loggedUser", user);
    
        if (user.getRole().equals("ADMIN")) {
            return "redirect:/admin/dashboard";
        }
    
        if (user.getRole().equals("COUNSELLOR")) {
            return "redirect:/counsellor/dashboard";
        }
    
        return "redirect:/student/dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/login";
    }

    @GetMapping("/forgot-password")
    public String forgotPassword() {
    
        return "forgot-password";
    
    }
    
    @PostMapping("/forgot-password")
    public String sendResetLink() {
    
        return "redirect:/login";
    
    }
}