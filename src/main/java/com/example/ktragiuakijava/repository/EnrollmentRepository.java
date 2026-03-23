package com.example.ktragiuakijava.repository;

import com.example.ktragiuakijava.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Set;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByStudentUsernameAndCourseId(String username, Long courseId);

    @Query("select e.course.id from Enrollment e where e.student.username = :username")
    Set<Long> findEnrolledCourseIdsByUsername(String username);

    @EntityGraph(attributePaths = {"course"})
    List<Enrollment> findByStudentUsernameOrderByEnrollDateDesc(String username);
}


