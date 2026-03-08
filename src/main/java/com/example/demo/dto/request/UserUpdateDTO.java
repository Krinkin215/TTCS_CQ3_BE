package com.example.demo.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDTO {

    //String se dung @NotBlank
    @NotBlank(message = "Vui lòng không để trống họ và tên")
    @Size(max = 100)
    private String fullName;

    //LocalDate se dung @NotNull
    @NotNull(message = "Vui lòng không để trống ngày sinh")
    private LocalDate dateOfBirth;
}
