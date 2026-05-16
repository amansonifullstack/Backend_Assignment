package com.platformcommons.sms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseRequest {

    @NotBlank(message = "Course name is required")
    private String courseName;

    private String description;

    @NotBlank(message = "Course type is required")
    private String courseType;

    @NotBlank(message = "Duration is required")
    private String duration;

    private String topics;
}
