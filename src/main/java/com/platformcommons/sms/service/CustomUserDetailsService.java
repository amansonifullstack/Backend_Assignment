package com.platformcommons.sms.service;

import com.platformcommons.sms.entity.AdminUser;
import com.platformcommons.sms.entity.Student;
import com.platformcommons.sms.repository.AdminUserRepository;
import com.platformcommons.sms.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final AdminUserRepository adminUserRepository;
    private final StudentRepository studentRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Try admin first
        return adminUserRepository.findByUsername(username)
                .map(admin -> new org.springframework.security.core.userdetails.User(
                        admin.getUsername(),
                        admin.getPassword(),
                        List.of(new SimpleGrantedAuthority("ROLE_" + admin.getRole()))
                ))
                .orElseGet(() ->
                        // Try student by studentCode
                        studentRepository.findByStudentCode(username)
                                .map(student -> new org.springframework.security.core.userdetails.User(
                                        student.getStudentCode(),
                                        student.getStudentCode(), // placeholder password; real auth via /student/validate
                                        List.of(new SimpleGrantedAuthority("ROLE_STUDENT"))
                                ))
                                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username))
                );
    }
}
