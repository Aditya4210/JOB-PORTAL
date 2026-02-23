package com.example.in.service;

import com.example.in.entity.Job;
import com.example.in.entity.JobApplication;
import com.example.in.entity.User;
import com.example.in.repository.JobApplicationRepository;
import com.example.in.repository.JobRepository;
import com.example.in.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;

@Service
public class JobApplicationService {

    @Autowired
    private JobApplicationRepository applicationRepository;

    @Autowired
    private JobApplicationRepository jobApplicationRepository;


    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    // Apply for job
    public JobApplication applyJob(Long jobId, String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new RuntimeException("Job not found"));

        // If already applied, return null instead of throwing exception
        if (applicationRepository.existsByUserAndJob(user, job)) {
            return null;
        }

        JobApplication application = new JobApplication();
        application.setUser(user);
        application.setJob(job);
        application.setStatus("APPLIED");

        return applicationRepository.save(application);
    }

    // Employer views applicants for a job
    public List<JobApplication> getApplicants(Long jobId) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new RuntimeException("Job not found"));

        return applicationRepository.findByJob(job);
    }

    // Job seeker views applied jobs
    public List<JobApplication> getMyApplications(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return applicationRepository.findByUser(user);
    }

    public File getApplicantResume(Long applicationId) {

        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        User user = application.getUser();

        if (user.getResumePath() == null) {
            throw new RuntimeException("Resume not uploaded");
        }

        return new File(user.getResumePath());
    }

    public List<JobApplication> getApplicantsByJob(Long jobId) {
        return jobApplicationRepository.findByJobId(jobId);
    }

    public void acceptApplication(Long id) {

        JobApplication application =
                jobApplicationRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("Application not found"));

        application.setStatus("ACCEPTED");
        jobApplicationRepository.save(application);
    }

    public void rejectApplication(Long id) {

        JobApplication app = jobApplicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        app.setStatus("REJECTED");
        jobApplicationRepository.save(app);
    }


}
