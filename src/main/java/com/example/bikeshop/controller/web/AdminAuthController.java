package com.example.bikeshop.controller.web;

import com.example.bikeshop.config.AdminAuthInterceptor;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminAuthController {

    private final String adminUsername;
    private final String adminPassword;

    public AdminAuthController(@Value("${bikeshop.admin.username}") String adminUsername,
                               @Value("${bikeshop.admin.password}") String adminPassword) {
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @GetMapping("/admin")
    public String root() {
        return "redirect:/admin/bikes";
    }

    @GetMapping("/admin/login")
    public String loginForm() {
        return "admin/login";
    }

    @PostMapping("/admin/login")
    public String login(@RequestParam String username, @RequestParam String password,
                        HttpSession session, Model model) {
        if (adminUsername.equals(username) && adminPassword.equals(password)) {
            session.setAttribute(AdminAuthInterceptor.SESSION_KEY, Boolean.TRUE);
            return "redirect:/admin/bikes";
        }
        model.addAttribute("error", "Wrong username or password");
        return "admin/login";
    }

    @PostMapping("/admin/logout")
    public String logout(HttpSession session) {
        session.removeAttribute(AdminAuthInterceptor.SESSION_KEY);
        return "redirect:/";
    }
}
