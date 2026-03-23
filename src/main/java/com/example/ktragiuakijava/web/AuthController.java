package com.example.ktragiuakijava.web;

import com.example.ktragiuakijava.service.StudentService;
import com.example.ktragiuakijava.web.dto.RegisterForm;
import jakarta.validation.Valid;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final StudentService studentService;
    private final Environment environment;

    public AuthController(StudentService studentService, Environment environment) {
        this.studentService = studentService;
        this.environment = environment;
    }

    @GetMapping("/login")
    public String showLoginPage(
            @RequestParam(name = "error", required = false) String error,
            @RequestParam(name = "logout", required = false) String logout,
            @RequestParam(name = "oauth", required = false) String oauth,
            Authentication authentication,
            Model model
    ) {
        if (isAuthenticated(authentication)) {
            return "redirect:/home";
        }

        model.addAttribute("loginError", error != null);
        model.addAttribute("loggedOut", logout != null);
        model.addAttribute("googleLoginEnabled", isGoogleOAuthConfigured());
        model.addAttribute("oauthError", "not-configured".equalsIgnoreCase(oauth));
        return "login";
    }

    @GetMapping("/oauth2/google")
    public String startGoogleLogin(Authentication authentication) {
        if (isAuthenticated(authentication)) {
            return "redirect:/home";
        }
        if (!isGoogleOAuthConfigured()) {
            return "redirect:/login?oauth=not-configured";
        }
        return "redirect:/oauth2/authorization/google";
    }

    @GetMapping("/register")
    public String showRegisterForm(Authentication authentication, Model model) {
        if (isAuthenticated(authentication)) {
            return "redirect:/home";
        }

        model.addAttribute("registerForm", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("registerForm") RegisterForm form,
            BindingResult bindingResult,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        if (isAuthenticated(authentication)) {
            return "redirect:/home";
        }

        if (studentService.existsByUsername(form.getUsername())) {
            bindingResult.rejectValue("username", "duplicate", "Username đã tồn tại");
        }
        if (studentService.existsByEmail(form.getEmail())) {
            bindingResult.rejectValue("email", "duplicate", "Email đã được sử dụng");
        }

        if (bindingResult.hasErrors()) {
            return "register";
        }

        studentService.registerStudent(form);
        redirectAttributes.addFlashAttribute("successMessage", "Đăng ký thành công. Bạn có thể đăng nhập ngay.");
        return "redirect:/home";
    }

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    private boolean isGoogleOAuthConfigured() {
        String clientId = environment.getProperty("spring.security.oauth2.client.registration.google.client-id", "");
        String clientSecret = environment.getProperty("spring.security.oauth2.client.registration.google.client-secret", "");
        return !clientId.isBlank() && !clientSecret.isBlank();
    }
}






