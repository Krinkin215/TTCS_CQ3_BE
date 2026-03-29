package com.example.demo.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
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
public class UserRegisterDTO {

    //sau này có thể bổ sung JsonProperty tùy vào cách front gửi đúng field Json
    @NotBlank(message = "Bạn chưa có Fulname")
    @Size(max=100)
    private String fullName;

    @NotBlank(message = "Bạn chưa có Username")
    private String username;

    @NotNull(message = "Bạn chưa có Date of birth")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Bạn chưa có Email")
    @Email(message = "Email không hợp lệ")
    private String email;

    @NotBlank(message = "Bạn chưa có Password")
    @Size(min = 5, message = "Password tối thiểu 5 ký tự")
    private String password;

    @JsonProperty("retypePassword")
    @NotBlank(message = "Bạn chưa có Retype Password")
    private String retypePassword;
}
