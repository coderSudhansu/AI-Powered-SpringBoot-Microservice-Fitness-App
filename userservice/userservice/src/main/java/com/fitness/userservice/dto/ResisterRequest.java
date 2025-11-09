package com.fitness.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResisterRequest {
    @NotBlank(message = "Email is Required")
    @Email(message = "Invalid Email Format")
    private String email;

    private String keyClockId;

    @NotBlank(message = "Password is required")
    @Size(min = 6,message = "Password must have at least 6 Character")
    private String password;
    private String firstname;
    private String lastname;
}
