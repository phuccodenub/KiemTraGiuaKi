package com.example.ktragiuakijava.web;

import com.example.ktragiuakijava.service.EnrollmentService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.NoSuchElementException;

@Controller
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/enroll")
    public String enrollRoot() {
        return "redirect:/my-courses";
    }

    @GetMapping("/my-courses")
    public String myCourses(Authentication authentication, Model model) {
        model.addAttribute("enrollments", enrollmentService.getEnrollmentsByUsername(authentication.getName()));
        return "my-courses";
    }

    @PostMapping("/enroll/{courseId}")
    public String enrollCourse(
            @PathVariable Long courseId,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        try {
            enrollmentService.enrollByUsername(authentication.getName(), courseId);
            redirectAttributes.addFlashAttribute("successMessage", "Đăng ký học phần thành công.");
        } catch (IllegalStateException | NoSuchElementException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/enroll";
    }
}




