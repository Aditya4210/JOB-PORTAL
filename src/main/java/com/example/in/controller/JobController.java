package com.example.in.controller;

import com.example.in.entity.Job;
import com.example.in.service.JobService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/jobs")
public class JobController {

    @Autowired
    private JobService jobService;

    // Employer posts job
    @PreAuthorize("hasRole('EMPLOYER')")
    @PostMapping("/post")
    public Job postJob(@RequestBody Job job,
                       Authentication authentication) {

        String email = authentication.getName();
        return jobService.createJob(job, email);
    }

    // Anyone logged in can view jobs
    @GetMapping("/all")
    public List<Job> getAllJobs() {
        return jobService.getAllJobs();
    }

    // Employer sees own jobs
    @PreAuthorize("hasRole('EMPLOYER')")
    @GetMapping("/my-jobs")
    public List<Job> getMyJobs(Authentication authentication) {

        String email = authentication.getName();
        return jobService.getJobsByEmployer(email);
    }
}
