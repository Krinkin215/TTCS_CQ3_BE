package com.example.demo.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDTO {
    private Long userId;
    private String fullName;
    private String username;
    private String email;
    private LocalDate dateOfBirth;
    private String role;
    private LocalDateTime createdAt;

    //tính toán, sinh ra từ bảng khác
    private Integer totalScore;
    private Integer rank;
}
