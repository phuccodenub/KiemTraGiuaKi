package com.example.ktragiuakijava.service;

import com.example.ktragiuakijava.entity.Course;
import com.example.ktragiuakijava.repository.CourseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public Page<Course> getHomeCourses(int page, int size) {
        return getHomeCourses(page, size, null);
    }

    public Page<Course> getHomeCourses(int page, int size, String keyword) {
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? 5 : Math.min(size, 50);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.ASC, "id"));

        String trimmedKeyword = keyword == null ? "" : keyword.trim();
        if (trimmedKeyword.isEmpty()) {
            return courseRepository.findAll(pageable);
        }
        return courseRepository.findByNameContainingIgnoreCase(trimmedKeyword, pageable);
    }

    public Page<Course> getAdminCourses(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? 5 : Math.min(size, 50);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.ASC, "id"));
        return courseRepository.findAll(pageable);
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy học phần với id=" + id));
    }

    @Transactional
    public Course createCourse(Course course) {
        return courseRepository.save(course);
    }

    @Transactional
    public Course updateCourse(Long id, Course updatedCourse) {
        Course existing = getCourseById(id);
        existing.setName(updatedCourse.getName());
        existing.setCredits(updatedCourse.getCredits());
        existing.setLecturer(updatedCourse.getLecturer());
        existing.setImage(updatedCourse.getImage());
        return courseRepository.save(existing);
    }

    @Transactional
    public void deleteCourse(Long id) {
        Course existing = getCourseById(id);
        courseRepository.delete(existing);
    }
}




