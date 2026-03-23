package com.example.ktragiuakijava.web;

import com.example.ktragiuakijava.entity.Course;
import com.example.ktragiuakijava.service.CourseService;
import com.example.ktragiuakijava.service.EnrollmentService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Set;

@Controller
public class HomeController {

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public HomeController(CourseService courseService, EnrollmentService enrollmentService) {
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping({"/", "/home", "/courses"})
    public String home(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "5") int size,
            @RequestParam(name = "q", required = false) String keyword,
            Authentication authentication,
            Model model
    ) {
        Page<Course> coursePage = courseService.getHomeCourses(page, size, keyword);
        Set<Long> enrolledCourseIds = Set.of();
        if (authentication != null && !(authentication instanceof AnonymousAuthenticationToken) && authentication.isAuthenticated()) {
            enrolledCourseIds = enrollmentService.getEnrolledCourseIdsByUsername(authentication.getName());
        }

        model.addAttribute("coursePage", coursePage);
        model.addAttribute("enrolledCourseIds", enrolledCourseIds);
        model.addAttribute("searchKeyword", keyword == null ? "" : keyword.trim());
        model.addAttribute("currentPage", coursePage.getNumber());
        model.addAttribute("pageSize", coursePage.getSize());
        return "home";
    }
}




