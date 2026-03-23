package com.example.ktragiuakijava.service;

import com.example.ktragiuakijava.entity.Role;
import com.example.ktragiuakijava.entity.Student;
import com.example.ktragiuakijava.repository.RoleRepository;
import com.example.ktragiuakijava.repository.StudentRepository;
import com.example.ktragiuakijava.web.dto.RegisterForm;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean existsByUsername(String username) {
        if (username == null) {
            return false;
        }
        return studentRepository.existsByUsername(username.trim());
    }

    public boolean existsByEmail(String email) {
        if (email == null) {
            return false;
        }
        return studentRepository.existsByEmail(email.trim().toLowerCase());
    }

    @Transactional
    public Student registerStudent(RegisterForm form) {
        Role studentRole = roleRepository.findByName("STUDENT")
                .orElseGet(() -> roleRepository.save(new Role("STUDENT")));

        Student student = new Student();
        student.setUsername(form.getUsername().trim());
        student.setPassword(passwordEncoder.encode(form.getPassword()));
        student.setEmail(form.getEmail().trim().toLowerCase());
        student.addRole(studentRole);
        return studentRepository.save(student);
    }
}


