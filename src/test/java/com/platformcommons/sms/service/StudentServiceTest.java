package com.platformcommons.sms.service;

import com.platformcommons.sms.dto.StudentAdmissionRequest;
import com.platformcommons.sms.dto.StudentResponse;
import com.platformcommons.sms.entity.Student;
import com.platformcommons.sms.repository.CourseRepository;
import com.platformcommons.sms.repository.StudentRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private StudentService studentService;

    private Student testStudent;

    @BeforeEach
    void setUp() {
        testStudent = Student.builder()
                .id(1L)
                .name("Rahul Sharma")
                .dateOfBirth(LocalDate.of(2000, 5, 15))
                .gender("Male")
                .studentCode("STU001")
                .build();
    }

    @Test
    void admitStudent_ShouldCreateStudentSuccessfully() {
        StudentAdmissionRequest request = StudentAdmissionRequest.builder()
                .name("Rahul Sharma")
                .dateOfBirth(LocalDate.of(2000, 5, 15))
                .gender("Male")
                .studentCode("STU001")
                .build();

        when(studentRepository.existsByStudentCode("STU001")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenReturn(testStudent);

        StudentResponse response = studentService.admitStudent(request);

        assertThat(response).isNotNull();
        assertThat(response.getName()).isEqualTo("Rahul Sharma");
        assertThat(response.getStudentCode()).isEqualTo("STU001");

        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void admitStudent_ShouldThrowException_WhenStudentCodeAlreadyExists() {
        StudentAdmissionRequest request = StudentAdmissionRequest.builder()
                .name("Rahul Sharma")
                .dateOfBirth(LocalDate.of(2000, 5, 15))
                .gender("Male")
                .studentCode("STU001")
                .build();

        when(studentRepository.existsByStudentCode("STU001")).thenReturn(true);

        assertThatThrownBy(() -> studentService.admitStudent(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("STU001");

        verify(studentRepository, never()).save(any());
    }

    @Test
    void getStudentById_ShouldReturnStudent_WhenExists() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(testStudent));

        StudentResponse response = studentService.getStudentById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Rahul Sharma");
    }

    @Test
    void getStudentById_ShouldThrowException_WhenNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getStudentById(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void searchByName_ShouldReturnMatchingStudents() {
        when(studentRepository.findByNameContainingIgnoreCase("Rahul"))
                .thenReturn(List.of(testStudent));

        List<StudentResponse> results = studentService.searchByName("Rahul");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Rahul Sharma");
    }

    @Test
    void validateStudent_ShouldReturnTrue_WhenCredentialsMatch() {
        when(studentRepository.findByStudentCodeAndDateOfBirth("STU001", LocalDate.of(2000, 5, 15)))
                .thenReturn(Optional.of(testStudent));

        boolean result = studentService.validateStudent("STU001", LocalDate.of(2000, 5, 15));

        assertThat(result).isTrue();
    }

    @Test
    void validateStudent_ShouldReturnFalse_WhenCredentialsDontMatch() {
        when(studentRepository.findByStudentCodeAndDateOfBirth(anyString(), any()))
                .thenReturn(Optional.empty());

        boolean result = studentService.validateStudent("WRONG", LocalDate.of(1999, 1, 1));

        assertThat(result).isFalse();
    }
}
