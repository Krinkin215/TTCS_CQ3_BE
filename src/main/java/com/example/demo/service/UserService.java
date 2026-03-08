package com.example.demo.service;

import com.example.demo.dto.request.UserLoginDTO;
import com.example.demo.dto.request.UserRegisterDTO;
import com.example.demo.dto.request.ChangePasswordDTO;
import com.example.demo.dto.request.UserUpdateDTO;
import com.example.demo.dto.response.UserResponseDTO;

public interface UserService {

    UserResponseDTO register(UserRegisterDTO request);
    UserResponseDTO login(UserLoginDTO request);
    void changePassword(String email, ChangePasswordDTO request);
    UserResponseDTO update(String email, UserUpdateDTO request);
}
