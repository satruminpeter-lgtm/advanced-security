package com.example.demo.DTO;

import jakarta.validation.constraints.Email;
import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

@Data
public class HeadDptRequest {
    @NotBlank
    private String firstName;
    @NotBlank private String lastName;
    @Email
    @NotBlank private String email;
    @NotBlank private String password;
    @NotBlank private String department;
    @NotBlank private String gender;
}
