package com.platformcommons.sms.service;

import com.platformcommons.sms.dto.*;
import com.platformcommons.sms.entity.Address;
import com.platformcommons.sms.entity.Course;
import com.platformcommons.sms.entity.Student;
import com.platformcommons.sms.repository.CourseRepository;
import com.platformcommons.sms.repository.StudentRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public StudentResponse admitStudent(StudentAdmissionRequest request) {
        if (studentRepository.existsByStudentCode(request.getStudentCode())) {
            throw new IllegalArgumentException("Student with code " + request.getStudentCode() + " already exists");
        }

        Student student = Student.builder()
                .name(request.getName())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .studentCode(request.getStudentCode())
                .email(request.getEmail())
                .mobileNumber(request.getMobileNumber())
                .fatherName(request.getFatherName())
                .motherName(request.getMotherName())
                .build();

        if (request.getAddresses() != null) {
            List<Address> addresses = request.getAddresses().stream()
                    .map(dto -> Address.builder()
                            .street(dto.getStreet())
                            .city(dto.getCity())
                            .state(dto.getState())
                            .pincode(dto.getPincode())
                            .addressType(dto.getAddressType())
                            .student(student)
                            .build())
                    .collect(Collectors.toList());
            student.setAddresses(addresses);
        }

        Student saved = studentRepository.save(student);
        return mapToStudentResponse(saved);
    }

    @Transactional
    public StudentResponse updateProfile(Long studentId, StudentProfileUpdateRequest request) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));

        if (request.getEmail() != null) student.setEmail(request.getEmail());
        if (request.getMobileNumber() != null) student.setMobileNumber(request.getMobileNumber());
        if (request.getFatherName() != null) student.setFatherName(request.getFatherName());
        if (request.getMotherName() != null) student.setMotherName(request.getMotherName());

        if (request.getAddresses() != null) {
            student.getAddresses().clear();
            List<Address> newAddresses = request.getAddresses().stream()
                    .map(dto -> Address.builder()
                            .street(dto.getStreet())
                            .city(dto.getCity())
                            .state(dto.getState())
                            .pincode(dto.getPincode())
                            .addressType(dto.getAddressType())
                            .student(student)
                            .build())
                    .collect(Collectors.toList());
            student.getAddresses().addAll(newAddresses);
        }

        Student updated = studentRepository.save(student);
        return mapToStudentResponse(updated);
    }

    @Transactional
    public void assignCourse(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + courseId));

        student.getCourses().add(course);
        studentRepository.save(student);
    }

    @Transactional
    public void leaveCourse(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Course not found with id: " + courseId));

        student.getCourses().remove(course);
        studentRepository.save(student);
    }

    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + id));
        return mapToStudentResponse(student);
    }

    public StudentResponse getStudentByCode(String code) {
        Student student = studentRepository.findByStudentCode(code)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with code: " + code));
        return mapToStudentResponse(student);
    }

    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::mapToStudentResponse)
                .collect(Collectors.toList());
    }

    public List<StudentResponse> searchByName(String name) {
        return studentRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::mapToStudentResponse)
                .collect(Collectors.toList());
    }

    public List<StudentResponse> getStudentsByCourse(Long courseId) {
        return studentRepository.findByCourseId(courseId).stream()
                .map(this::mapToStudentResponse)
                .collect(Collectors.toList());
    }

    public boolean validateStudent(String studentCode, java.time.LocalDate dateOfBirth) {
        return studentRepository.findByStudentCodeAndDateOfBirth(studentCode, dateOfBirth).isPresent();
    }

    public List<CourseResponse> getStudentCourses(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        return student.getCourses().stream()
                .map(this::mapToCourseResponse)
                .collect(Collectors.toList());
    }

    public List<CourseResponse> searchStudentCourses(Long studentId, String keyword) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        return student.getCourses().stream()
                .filter(c -> c.getCourseName().toLowerCase().contains(keyword.toLowerCase())
                        || (c.getTopics() != null && c.getTopics().toLowerCase().contains(keyword.toLowerCase())))
                .map(this::mapToCourseResponse)
                .collect(Collectors.toList());
    }

    private StudentResponse mapToStudentResponse(Student student) {
        return StudentResponse.builder()
                .id(student.getId())
                .name(student.getName())
                .dateOfBirth(student.getDateOfBirth())
                .gender(student.getGender())
                .studentCode(student.getStudentCode())
                .email(student.getEmail())
                .mobileNumber(student.getMobileNumber())
                .fatherName(student.getFatherName())
                .motherName(student.getMotherName())
                .addresses(student.getAddresses().stream()
                        .map(a -> AddressDto.builder()
                                .id(a.getId())
                                .street(a.getStreet())
                                .city(a.getCity())
                                .state(a.getState())
                                .pincode(a.getPincode())
                                .addressType(a.getAddressType())
                                .build())
                        .collect(Collectors.toList()))
                .courses(student.getCourses().stream()
                        .map(this::mapToCourseResponse)
                        .collect(Collectors.toSet()))
                .build();
    }

    private CourseResponse mapToCourseResponse(Course course) {
        return CourseResponse.builder()
                .id(course.getId())
                .courseName(course.getCourseName())
                .description(course.getDescription())
                .courseType(course.getCourseType())
                .duration(course.getDuration())
                .topics(course.getTopics())
                .build();
    }
}
