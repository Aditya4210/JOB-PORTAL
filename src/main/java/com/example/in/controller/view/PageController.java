package com.example.in.controller.view;

import com.example.in.entity.JobApplication;
import com.example.in.service.JobApplicationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import com.example.in.entity.Job;
import com.example.in.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Controller
public class PageController {

    @Autowired
    private JobApplicationService jobApplicationService;


    @Autowired
    private JobService jobService;


    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @GetMapping("/jobs-page")
    public String jobsPage(Model model,
                           Authentication authentication) {

        String email = authentication.getName();

        List<Job> jobs = jobService.getAllJobs();

        // Map<JobId, Status>
        Map<Long, String> jobStatusMap =
                jobApplicationService.getJobStatusForUser(email);

        model.addAttribute("jobs", jobs);
        model.addAttribute("jobStatusMap", jobStatusMap);

        return "jobs";
    }

    @GetMapping("/my-applications-page")
    public String myApplicationsPage(Model model,
                                     Authentication authentication) {

        String email = authentication.getName();
        model.addAttribute(
                "applications",
                jobApplicationService.getMyApplications(email)
        );

        return "my-applications";
    }


    @PreAuthorize("hasRole('JOBSEEKER')")
    @PostMapping("/apply-job/{id}")
    public String applyJobFromUI(@PathVariable Long id,
                                 Authentication authentication) {

        String email = authentication.getName();

        JobApplication application =
                jobApplicationService.applyJob(id, email);

        // If already applied
        if (application == null) {
            return "redirect:/jobs-page?alreadyApplied";
        }

        return "redirect:/my-applications-page";
    }

    @GetMapping("/employer-dashboard")
    @PreAuthorize("hasRole('EMPLOYER')")
    public String employerDashboard(Model model,
                                    Authentication authentication) {

        String email = authentication.getName();
        model.addAttribute(
                "jobs",
                jobService.getJobsByEmployer(email)
        );

        return "employer-dashboard";
    }

    @GetMapping("/view-applicants/{jobId}")
    @PreAuthorize("hasRole('EMPLOYER')")
    public String viewApplicants(@PathVariable Long jobId,
                                 Model model) {

        model.addAttribute(
                "applications",
                jobApplicationService.getApplicants(jobId)
        );

        return "view-applicants";
    }

    @GetMapping("/post-job-page")
    @PreAuthorize("hasRole('EMPLOYER')")
    public String postJobPage(Model model) {
        model.addAttribute("job", new Job());
        return "post-job";
    }

    @PostMapping("/post-job")
    @PreAuthorize("hasRole('EMPLOYER')")
    public String saveJobFromUI(@ModelAttribute Job job,
                                Authentication authentication) {

        String employerEmail = authentication.getName();
        jobService.saveJob(job, employerEmail);

        return "redirect:/employer-dashboard";
    }

    @PreAuthorize("hasRole('EMPLOYER')")
    @GetMapping("/applications/accept/{id}")
    public String acceptApplication(@PathVariable Long id) {

        jobApplicationService.acceptApplication(id);

        return "redirect:/employer-dashboard";
    }

    @PreAuthorize("hasRole('EMPLOYER')")
    @GetMapping("/applications/reject/{id}")
    public String rejectApplication(@PathVariable Long id) {

        jobApplicationService.rejectApplication(id);
        return "redirect:/employer-dashboard";
    }


}




