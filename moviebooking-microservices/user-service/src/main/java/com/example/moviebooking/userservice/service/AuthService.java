package com.example.moviebooking.userservice.service;

import com.example.moviebooking.userservice.dto.AuthResponse;
import com.example.moviebooking.userservice.dto.LoginRequest;
import com.example.moviebooking.userservice.dto.RegisterRequest;
import com.example.moviebooking.userservice.dto.RegisterResponse;
import com.example.moviebooking.userservice.entity.Role;
import com.example.moviebooking.userservice.entity.User;
import com.example.moviebooking.userservice.exception.EmailAlreadyExistsException;
import com.example.moviebooking.userservice.exception.InvalidCredentialsException;
import com.example.moviebooking.userservice.repository.UserRepository;
import com.example.moviebooking.userservice.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Email already registered");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.ROLE_USER);
        userRepository.save(user);

        return new RegisterResponse("Registration successful. Please login to continue.", user.getEmail());
    }

    public AuthResponse login(LoginRequest request) {
        // AuthenticationManager is gone; same check, done directly.
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        return new AuthResponse(jwtService.generateToken(user));
    }
}
