package com.example.jobportal.controller;

import com.example.jobportal.entity.Application;
import com.example.jobportal.entity.Job;
import com.example.jobportal.entity.User;
import com.example.jobportal.service.ApplicationService;
import com.example.jobportal.service.JobService;
import com.example.jobportal.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private JobService jobService;

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private UserService userService;

    private User getLoggedInUser(Authentication authentication) {
        return userService.findByEmail(authentication.getName()).orElse(null);
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        User user = getLoggedInUser(authentication);
        model.addAttribute("user", user);
        model.addAttribute("applications", applicationService.getApplicationsByUser(user.getId()));
        return "student/dashboard";
    }

    @GetMapping("/jobs")
    public String searchJobs(@RequestParam(value = "keyword", required = false) String keyword, Model model, Authentication authentication) {
        model.addAttribute("user", getLoggedInUser(authentication));
        model.addAttribute("jobs", jobService.searchJobs(keyword));
        model.addAttribute("keyword", keyword);
        return "student/jobs";
    }

    @PostMapping("/apply/{jobId}")
    public String applyForJob(@PathVariable Long jobId, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            User user = getLoggedInUser(authentication);
            Job job = jobService.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found"));
            applicationService.applyForJob(user, job);
            redirectAttributes.addFlashAttribute("success", "Successfully applied for " + job.getTitle());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/jobs";
    }

    @PostMapping("/uploadResume")
    public String uploadResume(@RequestParam("file") MultipartFile file, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            User user = getLoggedInUser(authentication);
            userService.saveResume(user, file);
            redirectAttributes.addFlashAttribute("success", "Resume uploaded successfully");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Failed to upload resume");
        }
        return "redirect:/student/dashboard";
    }
}
