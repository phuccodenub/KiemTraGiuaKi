package com.example.ktragiuakijava.entity;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.persistence.*;

@Entity
@Table(name = "course")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên học phần không được để trống")
    @Size(max = 200, message = "Tên học phần tối đa 200 ký tự")
    @Column(nullable = false, length = 200)
    private String name;

    @Size(max = 500, message = "Đường dẫn ảnh tối đa 500 ký tự")
    @Pattern(regexp = "^(https?://.*)?$", message = "URL ảnh phải bắt đầu bằng http:// hoặc https://")
    @Column(length = 500)
    private String image;

    @Min(value = 1, message = "Số tín chỉ phải lớn hơn hoặc bằng 1")
    @Column(nullable = false)
    private Integer credits;

    @NotBlank(message = "Tên giảng viên không được để trống")
    @Size(max = 200, message = "Tên giảng viên tối đa 200 ký tự")
    @Column(nullable = false, length = 200)
    private String lecturer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    public Course() {
    }

    public Course(String name, String image, Integer credits, String lecturer, Category category) {
        this.name = name;
        this.image = image;
        this.credits = credits;
        this.lecturer = lecturer;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Integer getCredits() {
        return credits;
    }

    public void setCredits(Integer credits) {
        this.credits = credits;
    }

    public String getLecturer() {
        return lecturer;
    }

    public void setLecturer(String lecturer) {
        this.lecturer = lecturer;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}



