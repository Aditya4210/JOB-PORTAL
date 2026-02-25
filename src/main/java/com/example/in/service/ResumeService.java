package com.example.in.service;

import com.example.in.entity.User;
import com.example.in.repository.UserRepository;
import com.example.in.repository.JobApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Service
public class ResumeService {

    private static final String UPLOAD_DIR =
            System.getProperty("user.dir") + "/uploads/resumes/";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobApplicationRepository jobApplicationRepository;

    public String uploadResume(MultipartFile file, String email) throws IOException {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        String filePath = UPLOAD_DIR + fileName;

        File folder = new File(UPLOAD_DIR);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        file.transferTo(new File(filePath));

        user.setResumePath(filePath);
        userRepository.save(user);

        return "Resume uploaded successfully";
    }

    public File getResume(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getResumePath() == null) {
            throw new RuntimeException("Resume not uploaded");
        }

        return new File(user.getResumePath());
    }

    // ✅ NEW METHOD FOR EMPLOYER DOWNLOAD
    public File getResumeByApplicationId(Long applicationId) {

        var application = jobApplicationRepository
                .findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        User user = application.getUser();

        if (user.getResumePath() == null) {
            throw new RuntimeException("Resume not uploaded");
        }

        return new File(user.getResumePath());
    }
}