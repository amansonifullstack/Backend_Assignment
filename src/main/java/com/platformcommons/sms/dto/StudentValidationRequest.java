package com.platformcommons.sms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentValidationRequest {

    @NotBlank(message = "Student code is required")
    private String studentCode;

    @NotNull(message = "Date of birth is required")
    private LocalDate dateOfBirth;
}
