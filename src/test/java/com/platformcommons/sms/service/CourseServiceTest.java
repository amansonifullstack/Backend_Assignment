package com.platformcommons.sms.service;

import com.platformcommons.sms.dto.CourseRequest;
import com.platformcommons.sms.dto.CourseResponse;
import com.platformcommons.sms.entity.Course;
import com.platformcommons.sms.repository.CourseRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    private Course testCourse;

    @BeforeEach
    void setUp() {
        testCourse = Course.builder()
                .id(1L)
                .courseName("Java Programming")
                .description("Core and advanced Java")
                .courseType("Technical")
                .duration("3 months")
                .topics("OOP, Collections, Spring Boot")
                .build();
    }

    @Test
    void createCourse_ShouldCreateSuccessfully() {
        CourseRequest request = CourseRequest.builder()
                .courseName("Java Programming")
                .description("Core and advanced Java")
                .courseType("Technical")
                .duration("3 months")
                .topics("OOP, Collections, Spring Boot")
                .build();

        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);

        CourseResponse response = courseService.createCourse(request);

        assertThat(response.getCourseName()).isEqualTo("Java Programming");
        assertThat(response.getCourseType()).isEqualTo("Technical");
        verify(courseRepository).save(any(Course.class));
    }

    @Test
    void getCourseById_ShouldReturnCourse_WhenExists() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(testCourse));

        CourseResponse response = courseService.getCourseById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getCourseName()).isEqualTo("Java Programming");
    }

    @Test
    void getCourseById_ShouldThrowException_WhenNotFound() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.getCourseById(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void searchCourses_ShouldReturnMatchingCourses() {
        when(courseRepository.findByCourseNameContainingIgnoreCaseOrTopicsContainingIgnoreCase("Java", "Java"))
                .thenReturn(List.of(testCourse));

        List<CourseResponse> results = courseService.searchCourses("Java");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getCourseName()).isEqualTo("Java Programming");
    }

    @Test
    void deleteCourse_ShouldDeleteSuccessfully() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(testCourse));

        courseService.deleteCourse(1L);

        verify(courseRepository).delete(testCourse);
    }
}
