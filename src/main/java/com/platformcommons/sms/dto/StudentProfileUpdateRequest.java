package com.platformcommons.sms.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProfileUpdateRequest {

    private String email;
    private String mobileNumber;
    private String fatherName;
    private String motherName;
    private List<AddressDto> addresses;
}
