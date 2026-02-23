package com.example.in.service;

import com.example.in.entity.Job;
import com.example.in.entity.User;
import com.example.in.repository.JobRepository;
import com.example.in.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobService {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private UserRepository userRepository;

    // Create Job
    public Job createJob(Job job, String employerEmail) {

        User employer = userRepository.findByEmail(employerEmail)
                .orElseThrow(() -> new RuntimeException("Employer not found"));

        job.setEmployer(employer);

        return jobRepository.save(job);
    }

    // Get All Jobs
    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    // Get Jobs by Employer
    public List<Job> getJobsByEmployer(String email) {

        User employer = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Employer not found"));

        return jobRepository.findByPostedBy(employer);
    }

    public void saveJob(Job job, String email) {

        User employer = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Employer not found"));

        job.setPostedBy(employer);

        jobRepository.save(job);
    }


}
