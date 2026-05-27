package com.example.jobportal.controller;

import com.example.jobportal.entity.ApplicationStatus;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/employer")
public class EmployerController {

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
        model.addAttribute("jobs", jobService.findJobsByEmployer(user.getId()));
        return "employer/dashboard";
    }

    @GetMapping("/job/new")
    public String newJobForm(Model model, Authentication authentication) {
        model.addAttribute("job", new Job());
        model.addAttribute("user", getLoggedInUser(authentication));
        return "employer/job_form";
    }

    @PostMapping("/job/save")
    public String saveJob(@ModelAttribute("job") Job job, Authentication authentication, RedirectAttributes redirectAttributes) {
        User user = getLoggedInUser(authentication);
        job.setEmployer(user);
        jobService.saveJob(job);
        redirectAttributes.addFlashAttribute("success", "Job posted successfully.");
        return "redirect:/employer/dashboard";
    }

    @GetMapping("/job/{id}/edit")
    public String editJobForm(@PathVariable Long id, Model model, Authentication authentication) {
        Job job = jobService.findById(id).orElseThrow(() -> new RuntimeException("Job not found"));
        // Authorization check
        if (!job.getEmployer().getId().equals(getLoggedInUser(authentication).getId())) {
            return "redirect:/employer/dashboard";
        }
        model.addAttribute("job", job);
        model.addAttribute("user", getLoggedInUser(authentication));
        return "employer/job_form";
    }

    @PostMapping("/job/{id}/delete")
    public String deleteJob(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        Job job = jobService.findById(id).orElseThrow(() -> new RuntimeException("Job not found"));
        if (job.getEmployer().getId().equals(getLoggedInUser(authentication).getId())) {
            jobService.deleteJob(id);
            redirectAttributes.addFlashAttribute("success", "Job deleted successfully.");
        }
        return "redirect:/employer/dashboard";
    }

    @GetMapping("/job/{id}/applicants")
    public String viewApplicants(@PathVariable Long id, Model model, Authentication authentication) {
        Job job = jobService.findById(id).orElseThrow(() -> new RuntimeException("Job not found"));
        if (!job.getEmployer().getId().equals(getLoggedInUser(authentication).getId())) {
            return "redirect:/employer/dashboard";
        }
        model.addAttribute("job", job);
        model.addAttribute("applications", applicationService.getApplicationsByJob(id));
        model.addAttribute("user", getLoggedInUser(authentication));
        return "employer/applicants";
    }

    @PostMapping("/application/{appId}/status")
    public String updateApplicationStatus(@PathVariable Long appId, @RequestParam("status") ApplicationStatus status, Authentication authentication, RedirectAttributes redirectAttributes) {
        applicationService.updateApplicationStatus(appId, status);
        redirectAttributes.addFlashAttribute("success", "Application status updated successfully. An email has been sent to the candidate.");
        // Redirect back to applicants list. We'd need jobId for a clean redirect, but for simplicity, we redirect to dashboard.
        // Or we could parse referer header. For now, redirecting to dashboard.
        return "redirect:/employer/dashboard";
    }
}
