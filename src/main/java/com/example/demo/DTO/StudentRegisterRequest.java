package com.example.demo.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class StudentRegisterRequest {
    @NotBlank private String firstName;
    @NotBlank
    private String lastName;
    @NotBlank private String course;
    @NotBlank private String gender;
    @Email
    @NotBlank private String email;
    @NotBlank private String password;
}
