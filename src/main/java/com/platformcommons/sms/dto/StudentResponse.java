package com.platformcommons.sms.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentResponse {

    private Long id;
    private String name;
    private LocalDate dateOfBirth;
    private String gender;
    private String studentCode;
    private String email;
    private String mobileNumber;
    private String fatherName;
    private String motherName;
    private List<AddressDto> addresses;
    private Set<CourseResponse> courses;
}
