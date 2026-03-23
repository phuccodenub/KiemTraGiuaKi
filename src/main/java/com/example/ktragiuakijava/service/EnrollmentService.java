package com.example.ktragiuakijava.service;

import com.example.ktragiuakijava.entity.Course;
import com.example.ktragiuakijava.entity.Enrollment;
import com.example.ktragiuakijava.entity.Student;
import com.example.ktragiuakijava.repository.CourseRepository;
import com.example.ktragiuakijava.repository.EnrollmentRepository;
import com.example.ktragiuakijava.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            StudentRepository studentRepository,
            CourseRepository courseRepository
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    public Set<Long> getEnrolledCourseIdsByUsername(String username) {
        if (username == null || username.isBlank()) {
            return Set.of();
        }
        return enrollmentRepository.findEnrolledCourseIdsByUsername(username);
    }

    public List<Enrollment> getEnrollmentsByUsername(String username) {
        if (username == null || username.isBlank()) {
            return List.of();
        }
        return enrollmentRepository.findByStudentUsernameOrderByEnrollDateDesc(username);
    }

    @Transactional
    public void enrollByUsername(String username, Long courseId) {
        Student student = studentRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy sinh viên: " + username));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy học phần với id=" + courseId));

        if (enrollmentRepository.existsByStudentUsernameAndCourseId(username, courseId)) {
            throw new IllegalStateException("Bạn đã đăng ký học phần này rồi.");
        }

        Enrollment enrollment = new Enrollment(student, course, LocalDateTime.now());
        enrollmentRepository.save(enrollment);
    }
}


