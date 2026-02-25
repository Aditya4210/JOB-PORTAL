package com.example.in.repository;

import com.example.in.entity.Job;
import com.example.in.entity.JobApplication;
import com.example.in.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository
        extends JpaRepository<JobApplication, Long> {

    boolean existsByUserAndJob(User user, Job job);

    List<JobApplication> findByJob(Job job);

    List<JobApplication> findByUser(User user);

    Optional<JobApplication> findByUserAndJob(User user, Job job);

    List<JobApplication> findByJobId(Long jobId);

    List<JobApplication> findByUserEmail(String email);



}
