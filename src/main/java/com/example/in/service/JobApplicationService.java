package com.example.in.service;

import com.example.in.entity.Job;
import com.example.in.entity.JobApplication;
import com.example.in.entity.User;
import com.example.in.repository.JobApplicationRepository;
import com.example.in.repository.JobRepository;
import com.example.in.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class JobApplicationService {

    @Autowired
    private JobApplicationRepository jobApplicationRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private UserRepository userRepository;

    // ================================
    // APPLY JOB
    // ================================
    public JobApplication applyJob(Long jobId, String email) {

        User user = userRepository.findByEmail(email).orElseThrow();
        Job job = jobRepository.findById(jobId).orElseThrow();

        Optional<JobApplication> existing =
                jobApplicationRepository.findByUserAndJob(user, job);

        if (existing.isPresent()) {
            return null;
        }

        JobApplication application = new JobApplication();
        application.setUser(user);
        application.setJob(job);
        application.setStatus("PENDING");

        return jobApplicationRepository.save(application);
    }

    // ================================
    // JOB SEEKER APPLICATIONS
    // ================================
    public List<JobApplication> getMyApplications(String email) {
        return jobApplicationRepository.findByUserEmail(email);
    }

    // ================================
    // EMPLOYER VIEW APPLICANTS
    // ================================
    public List<JobApplication> getApplicants(Long jobId) {
        return jobApplicationRepository.findByJobId(jobId);
    }

    // ================================
    // ACCEPT APPLICATION
    // ================================
    public void acceptApplication(Long id) {

        JobApplication app =
                jobApplicationRepository.findById(id)
                        .orElseThrow();

        app.setStatus("ACCEPTED");
        jobApplicationRepository.save(app);
    }

    // ================================
    // REJECT APPLICATION
    // ================================
    public void rejectApplication(Long id) {

        JobApplication app =
                jobApplicationRepository.findById(id)
                        .orElseThrow();

        app.setStatus("REJECTED");
        jobApplicationRepository.save(app);
    }

    // ================================
    // JOB STATUS MAP FOR JOBS PAGE
    // ================================
    public Map<Long, String> getJobStatusForUser(String email) {

        List<JobApplication> apps =
                jobApplicationRepository.findByUserEmail(email);

        Map<Long, String> map = new HashMap<>();

        for (JobApplication app : apps) {
            map.put(app.getJob().getId(), app.getStatus());
        }

        return map;
    }
}