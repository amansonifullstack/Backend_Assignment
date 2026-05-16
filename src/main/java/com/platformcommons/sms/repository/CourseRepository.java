package com.platformcommons.sms.repository;

import com.platformcommons.sms.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByCourseNameContainingIgnoreCaseOrTopicsContainingIgnoreCase(
            String courseName, String topics);

    boolean existsByCourseName(String courseName);
}
