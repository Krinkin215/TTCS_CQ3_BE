package com.example.demo.service;

import com.example.demo.dto.request.UserLoginDTO;
import com.example.demo.dto.request.UserRegisterDTO;
import com.example.demo.dto.response.UserResponseDTO;

public interface UserService {
    UserResponseDTO register(UserRegisterDTO request);
    UserResponseDTO login(UserLoginDTO request);   //tra ve JWT token
}
