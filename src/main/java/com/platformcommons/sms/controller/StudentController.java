package com.platformcommons.sms.controller;

import com.platformcommons.sms.dto.*;
import com.platformcommons.sms.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
@Tag(name = "Student Operations", description = "Student self-service operations")
public class StudentController {

    private final StudentService studentService;

    @PostMapping("/validate")
    @Operation(summary = "Validate student identity using student_code and date_of_birth")
    public ResponseEntity<ApiResponse<Boolean>> validateStudent(
            @Valid @RequestBody StudentValidationRequest request) {
        boolean valid = studentService.validateStudent(request.getStudentCode(), request.getDateOfBirth());
        if (valid) {
            return ResponseEntity.ok(ApiResponse.success("Student identity verified", true));
        } else {
            return ResponseEntity.status(401).body(ApiResponse.error("Invalid student credentials"));
        }
    }

    @GetMapping("/{id}/profile")
    @Operation(summary = "Get student profile by ID")
    public ResponseEntity<ApiResponse<StudentResponse>> getProfile(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Profile fetched", studentService.getStudentById(id)));
    }

    @PutMapping("/{id}/profile")
    @Operation(summary = "Update student profile (email, mobile, parents' names, address)")
    public ResponseEntity<ApiResponse<StudentResponse>> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody StudentProfileUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Profile updated", studentService.updateProfile(id, request)));
    }

    @GetMapping("/{id}/courses")
    @Operation(summary = "Get all courses the student is enrolled in")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getMyCourses(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Courses fetched", studentService.getStudentCourses(id)));
    }

    @GetMapping("/{id}/courses/search")
    @Operation(summary = "Search topics/courses the student is assigned to")
    public ResponseEntity<ApiResponse<List<CourseResponse>>> searchMyCourses(
            @PathVariable Long id, @RequestParam String keyword) {
        return ResponseEntity.ok(ApiResponse.success("Search results", studentService.searchStudentCourses(id, keyword)));
    }

    @DeleteMapping("/{studentId}/courses/{courseId}/leave")
    @Operation(summary = "Leave a course")
    public ResponseEntity<ApiResponse<Void>> leaveCourse(
            @PathVariable Long studentId, @PathVariable Long courseId) {
        studentService.leaveCourse(studentId, courseId);
        return ResponseEntity.ok(ApiResponse.success("Successfully left the course", null));
    }
}
