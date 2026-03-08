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

    private String fullName;
    private String email;
    private LocalDate dateOfBirth;
    private Integer totalScore;
    private Integer rank;
    private String role;
    private LocalDateTime createdAt;
}
