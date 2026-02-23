package com.example.in.controller;

import com.example.in.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@Controller
@RequestMapping("/resume")
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    // Job Seeker uploads resume
    @PreAuthorize("hasRole('JOBSEEKER')")
    @PostMapping("/upload")
    public String uploadResume(@RequestParam("file") MultipartFile file,
                               Authentication authentication) throws IOException {

        String email = authentication.getName();
        return resumeService.uploadResume(file, email);
    }

    // Job Seeker downloads own resume
    @PreAuthorize("hasRole('JOBSEEKER')")
    @GetMapping("/download")
    public ResponseEntity<FileSystemResource> downloadResume(Authentication authentication) {

        String email = authentication.getName();
        File file = resumeService.getResume(email);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=" + file.getName())
                .contentType(MediaType.APPLICATION_PDF)
                .body(new FileSystemResource(file));
    }

    @PostMapping("/upload-resume")
    public String uploadResumeFromUI(@RequestParam("file") MultipartFile file,
                                     Authentication authentication) {

        try {
            String email = authentication.getName();
            resumeService.uploadResume(file, email);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "redirect:/my-applications-page";
    }

}
