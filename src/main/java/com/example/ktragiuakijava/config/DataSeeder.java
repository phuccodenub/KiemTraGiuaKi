package com.example.ktragiuakijava.config;

import com.example.ktragiuakijava.entity.Category;
import com.example.ktragiuakijava.entity.Course;
import com.example.ktragiuakijava.entity.Role;
import com.example.ktragiuakijava.entity.Student;
import com.example.ktragiuakijava.repository.CourseRepository;
import com.example.ktragiuakijava.repository.RoleRepository;
import com.example.ktragiuakijava.repository.StudentRepository;
import jakarta.transaction.Transactional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Pattern GENERIC_COURSE_NAME_PATTERN = Pattern.compile("^Học phần\\s+\\d+$");

    private static final List<String> COURSE_NAMES = Arrays.asList(
            "Lập trình Java cơ bản",
            "Cấu trúc dữ liệu và giải thuật",
            "Cơ sở dữ liệu",
            "Lập trình Web với Spring Boot",
            "Phân tích và thiết kế hệ thống",
            "Mạng máy tính",
            "Hệ điều hành",
            "Kiểm thử phần mềm",
            "An toàn bảo mật thông tin",
            "Trí tuệ nhân tạo ứng dụng",
            "Lập trình hướng đối tượng",
            "Phát triển ứng dụng di động",
            "Khai phá dữ liệu",
            "Điện toán đám mây",
            "Kỹ thuật phần mềm",
            "Thiết kế UI/UX cơ bản",
            "Quản lý dự án công nghệ thông tin"
    );

    private static final List<String> LECTURERS = Arrays.asList(
            "TS. Nguyen Minh Quan",
            "TS. Tran Thi Bao Chau",
            "ThS. Le Hoang Nam",
            "ThS. Pham Thu Ha",
            "TS. Doan Quoc Viet",
            "PGS.TS. Vu Thanh Long",
            "ThS. Bui Anh Tuan",
            "TS. Hoang Mai Anh"
    );

    // Direct image links (stable URLs) to avoid broken random-source endpoints.
    private static final List<String> COURSE_IMAGES = Arrays.asList(
            "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1461749280684-dccba630e2f6?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1515879218367-8466d910aaa4?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1451187580459-43490279c0fa?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1555949963-aa79dcee981c?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1531297484001-80022131f5a1?auto=format&fit=crop&w=1200&q=80"
    );

    private final CourseRepository courseRepository;
    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            CourseRepository courseRepository,
            RoleRepository roleRepository,
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.courseRepository = courseRepository;
        this.roleRepository = roleRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedRolesAndAdmin();

        if (courseRepository.count() > 0) {
            upgradeExistingDemoData();
            return;
        }

        // Minimal seeding for Câu 1 demo.
        // Category is optional for C1, so we keep it null to simplify first deliverable.
        List<Course> courses = new ArrayList<>();
        for (int i = 1; i <= 17; i++) {
            courses.add(new Course(
                    COURSE_NAMES.get((i - 1) % COURSE_NAMES.size()),
                    COURSE_IMAGES.get((i - 1) % COURSE_IMAGES.size()),
                    (i % 4) + 2,
                    LECTURERS.get((i - 1) % LECTURERS.size()),
                    (Category) null
            ));
        }
        courseRepository.saveAll(courses);
    }

    private void upgradeExistingDemoData() {
        List<Course> existingCourses = courseRepository.findAll();
        boolean changed = false;

        for (int i = 0; i < existingCourses.size(); i++) {
            Course course = existingCourses.get(i);

            if (course.getImage() == null
                    || course.getImage().contains("placehold.co")
                    || course.getImage().contains("source.unsplash.com")) {
                course.setImage(COURSE_IMAGES.get(i % COURSE_IMAGES.size()));
                changed = true;
            }

            if (course.getLecturer() == null || course.getLecturer().startsWith("GV ")) {
                course.setLecturer(LECTURERS.get(i % LECTURERS.size()));
                changed = true;
            }

            if (course.getName() == null || GENERIC_COURSE_NAME_PATTERN.matcher(course.getName()).matches()) {
                course.setName(COURSE_NAMES.get(i % COURSE_NAMES.size()));
                changed = true;
            }
        }

        if (changed) {
            courseRepository.saveAll(existingCourses);
        }
    }

    private void seedRolesAndAdmin() {
        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ADMIN")));
        roleRepository.findByName("STUDENT")
                .orElseGet(() -> roleRepository.save(new Role("STUDENT")));

        if (studentRepository.findByUsername("admin").isEmpty()) {
            Student admin = new Student();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setEmail("admin@course.local");
            admin.addRole(adminRole);
            studentRepository.save(admin);
        }
    }
}





