package com.example.in.service;

import com.example.in.config.JwtService;
import com.example.in.dto.AuthResponse;
import com.example.in.dto.LoginRequest;
import com.example.in.dto.RegisterRequest;
import com.example.in.entity.Role;
import com.example.in.entity.User;
import com.example.in.repository.RoleRepository;
import com.example.in.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthenticationManager authenticationManager;


    public AuthResponse register(RegisterRequest request) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        Role role = roleRepository.findByName(request.getRole())
                .orElseGet(() -> {
                    Role newRole = new Role();
                    newRole.setName(request.getRole());
                    return roleRepository.save(newRole);
                });

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );
        user.setRoles(Set.of(role));

        userRepository.save(user);


        UserDetails userDetails =
                new org.springframework.security.core.userdetails.User(
                        user.getEmail(),
                        user.getPassword(),
                        Set.of(new SimpleGrantedAuthority(role.getName()))
                );

        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(token);
    }


    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        UserDetails userDetails =
                new org.springframework.security.core.userdetails.User(
                        user.getEmail(),
                        user.getPassword(),
                        user.getRoles()
                                .stream()
                                .map(r -> new SimpleGrantedAuthority(r.getName()))
                                .toList()
                );

        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(token);
    }
}
