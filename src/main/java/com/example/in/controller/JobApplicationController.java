package com.example.in.controller;

import com.example.in.entity.JobApplication;
import com.example.in.service.JobApplicationService;
import com.example.in.service.ResumeService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.List;

@RestController
@RequestMapping("/applications")
public class JobApplicationController {

    @Autowired
    private JobApplicationService applicationService;

    // ✅ ADD THIS
    @Autowired
    private ResumeService resumeService;

    // ============================
    // Job seeker applies
    // ============================
    @PreAuthorize("hasRole('JOBSEEKER')")
    @PostMapping("/apply/{jobId}")
    public JobApplication applyJob(@PathVariable Long jobId,
                                   Authentication authentication) {

        String email = authentication.getName();
        return applicationService.applyJob(jobId, email);
    }

    // ============================
    // Employer views applicants
    // ============================
    @PreAuthorize("hasRole('EMPLOYER')")
    @GetMapping("/job/{jobId}")
    public List<JobApplication> getApplicants(@PathVariable Long jobId) {
        return applicationService.getApplicants(jobId);
    }

    // ============================
    // Job seeker views own applications
    // ============================
    @PreAuthorize("hasRole('JOBSEEKER')")
    @GetMapping("/my-applications")
    public List<JobApplication> myApplications(Authentication authentication) {

        String email = authentication.getName();
        return applicationService.getMyApplications(email);
    }

    // ============================
    // Employer downloads resume
    // ============================
    @PreAuthorize("hasRole('EMPLOYER')")
    @GetMapping("/resume/{applicationId}")
    public ResponseEntity<FileSystemResource> downloadApplicantResume(
            @PathVariable Long applicationId) {

        File file = resumeService.getResumeByApplicationId(applicationId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=" + file.getName())
                .contentType(MediaType.APPLICATION_PDF)
                .body(new FileSystemResource(file));
    }
}