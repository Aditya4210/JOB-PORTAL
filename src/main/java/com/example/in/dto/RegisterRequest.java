package com.example.in.dto;

import lombok.Data;

@Data
public class RegisterRequest {

    private String name;
    private String email;
    private String password;
    private String role;   // ROLE_ADMIN, ROLE_EMPLOYER, ROLE_JOBSEEKER
}
