package com.example.ktragiuakijava.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    @GetMapping({"/admin", "/admin/"})
    public String adminRoot() {
        return "redirect:/admin/courses";
    }
}

