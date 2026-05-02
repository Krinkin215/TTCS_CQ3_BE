package com.example.demo.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UpdateCollectionRequest {

    @NotBlank(message = "Tên Collection không được để trống")
    private String name;
}
