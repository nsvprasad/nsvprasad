package com.example.jobportal.controller;

import com.example.jobportal.entity.User;
import com.example.jobportal.service.JobService;
import com.example.jobportal.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private JobService jobService;

    private User getLoggedInUser(Authentication authentication) {
        return userService.findByEmail(authentication.getName()).orElse(null);
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        model.addAttribute("user", getLoggedInUser(authentication));
        model.addAttribute("users", userService.findAllUsers());
        model.addAttribute("jobs", jobService.findAllJobs());
        return "admin/dashboard";
    }
}
