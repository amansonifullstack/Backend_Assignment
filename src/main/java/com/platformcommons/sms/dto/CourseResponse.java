package com.platformcommons.sms.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseResponse {

    private Long id;
    private String courseName;
    private String description;
    private String courseType;
    private String duration;
    private String topics;
}
