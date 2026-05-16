package com.platformcommons.sms.controller;

import com.platformcommons.sms.dto.*;
import com.platformcommons.sms.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/students")
@RequiredArgsConstructor
@Tag(name = "Admin - Student Management", description = "Admin operations for managing students")
public class AdminStudentController {

    private final StudentService studentService;

    @PostMapping
    @Operation(summary = "Admit a new student")
    public ResponseEntity<ApiResponse<StudentResponse>> admitStudent(
            @Valid @RequestBody StudentAdmissionRequest request) {
        StudentResponse response = studentService.admitStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Student admitted successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all students")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getAllStudents() {
        return ResponseEntity.ok(ApiResponse.success("Students fetched", studentService.getAllStudents()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get student by ID")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Student fetched", studentService.getStudentById(id)));
    }

    @GetMapping("/code/{studentCode}")
    @Operation(summary = "Get student by student code")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentByCode(@PathVariable String studentCode) {
        return ResponseEntity.ok(ApiResponse.success("Student fetched", studentService.getStudentByCode(studentCode)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search students by name")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> searchByName(@RequestParam String name) {
        return ResponseEntity.ok(ApiResponse.success("Search results", studentService.searchByName(name)));
    }

    @GetMapping("/course/{courseId}")
    @Operation(summary = "Get students assigned to a particular course")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getStudentsByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success("Students in course", studentService.getStudentsByCourse(courseId)));
    }

    @PostMapping("/{studentId}/courses/{courseId}")
    @Operation(summary = "Assign a course to a student")
    public ResponseEntity<ApiResponse<Void>> assignCourse(
            @PathVariable Long studentId, @PathVariable Long courseId) {
        studentService.assignCourse(studentId, courseId);
        return ResponseEntity.ok(ApiResponse.success("Course assigned to student", null));
    }

    @DeleteMapping("/{studentId}/courses/{courseId}")
    @Operation(summary = "Remove course assignment from student")
    public ResponseEntity<ApiResponse<Void>> removeCourse(
            @PathVariable Long studentId, @PathVariable Long courseId) {
        studentService.leaveCourse(studentId, courseId);
        return ResponseEntity.ok(ApiResponse.success("Course removed from student", null));
    }
}
