package com.example.moviebooking.userservice.mapper;

import com.example.moviebooking.userservice.dto.UserResponse;
import com.example.moviebooking.userservice.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole().name());
        return response;
    }
}