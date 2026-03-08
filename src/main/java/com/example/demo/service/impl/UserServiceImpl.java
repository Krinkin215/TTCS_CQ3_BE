package com.example.demo.service.impl;

import com.example.demo.dto.request.UserLoginDTO;
import com.example.demo.dto.request.UserRegisterDTO;
import com.example.demo.dto.response.UserResponseDTO;
import com.example.demo.entity.UserEntity;
import com.example.demo.enums.Role;
import com.example.demo.respository.UserRepository;
import com.example.demo.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    //PasswordEncoder la bean khai bao trong SecurityConfig
    //Dung BCrypt de hash password, khong luu mat khau that vao DB

//    private final JwtService jwtService;
//    private final AuthenticationManager authenticationManager;
    @Transactional  //dam bao toan ven du lieu khi xay ra cac theo tac lam thay doi DB
    @Override
    public UserResponseDTO register(UserRegisterDTO request) {

        if(userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã được sử dung trước đây");
        }

        if(!request.getPassword().equals(request.getRetypePassword())) {
            throw new RuntimeException("Mật khẩu nhập lại không khớp");
        }

        //Tạo entity từ DTO để lưu vào DB
        UserEntity user = UserEntity.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .dateOfBirth(request.getDateOfBirth())
                .role(Role.USER)  //mặc định là user
                .totalScore(0)
                .build();

        UserEntity savedUser = userRepository.save(user);
        // save() tra ve entity da luu, co du thong tin bao gom user_id, created_at

        //Dung dto de tra ve, khong tra thang entity, vi chua ttin nhay cam (password)
        return toResponseDTO(savedUser);

    }

    @Override
    public UserResponseDTO login(UserLoginDTO request) {

        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Email sai hoặc mật khẩu không chính xác"));

        if(!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Email hoặc mật khẩu không chính xác");
        }

        return toResponseDTO(user);
    }

    //Method này chuyển Entity sang DTO, dùng chung cho register và login (toResponseDTO)
    private UserResponseDTO toResponseDTO(UserEntity user) {
        return UserResponseDTO.builder()
                .fullName(user.getFullName())
                .email(user.getEmail())
                .dateOfBirth(user.getDateOfBirth())
                .totalScore(user.getTotalScore())
                .rank(user.getRank())
                .role(user.getRole().name()) //.name() chuyen enum -> String: "USER" or "ADMIN"
                .createdAt(user.getCreatedAt())
                .build();
    }
}
