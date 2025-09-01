package com.example.demo.DTO;

import jakarta.validation.constraints.Email;
import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

@Data
public class TeacherRegisterRequest {
    @NotBlank
    private String firstName;
    @NotBlank private String lastName;
    @NotBlank private String subject;
    @NotBlank private String gender;
    @Email
    @NotBlank private String email;
    @NotBlank private String password;
}
