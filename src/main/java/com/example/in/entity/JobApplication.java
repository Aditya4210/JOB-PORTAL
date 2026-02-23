package com.example.in.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "job_applications")
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Job Seeker
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // Job
    @ManyToOne
    @JoinColumn(name = "job_id")
    private Job job;

    private String status = "PENDING";  // APPLIED, ACCEPTED, REJECTED
}
