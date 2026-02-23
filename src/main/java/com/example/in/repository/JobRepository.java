package com.example.in.repository;

import com.example.in.entity.Job;
import com.example.in.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByPostedBy(User user);

}
