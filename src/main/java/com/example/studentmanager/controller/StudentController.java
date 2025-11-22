package com.example.studentmanager.controller;

import com.example.studentmanager.entity.Student;
import com.example.studentmanager.entity.StudentStatus;
import com.example.studentmanager.service.ClassService;
import com.example.studentmanager.service.StudentService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;
    private final ClassService classService;

    public StudentController(StudentService studentService, ClassService classService) {
        this.studentService = studentService;
        this.classService = classService;
    }

    // 1. Trang danh sách sinh viên + Filter
    @GetMapping
    public String listStudents(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code,
            Model model) {

        List<Student> students = studentService.findAllStudents(name, code);
        model.addAttribute("students", students);
        model.addAttribute("statuses", StudentStatus.values());
        model.addAttribute("nameFilter", name);
        model.addAttribute("codeFilter", code);
        return "student-list";
    }

    // 2. Form tạo mới sinh viên
    @GetMapping("/new")
    public String showNewStudentForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("classes", classService.findAll());
        model.addAttribute("statuses", StudentStatus.values());
        return "student-form";
    }

    // 3. Xử lý Form tạo mới
    @PostMapping
    public String saveStudent(@Valid @ModelAttribute("student") Student student,
                              BindingResult result,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        // Custom validation cho Mã sinh viên (unique)
        if (student.getId() == null && !studentService.isCodeUnique(student.getCode())) {
            result.rejectValue("code", "error.student", "Mã sinh viên đã tồn tại.");
        }

        if (result.hasErrors()) {
            model.addAttribute("classes", classService.findAll());
            model.addAttribute("statuses", StudentStatus.values());
            return "student-form";
        }

        studentService.saveStudent(student);
        redirectAttributes.addFlashAttribute("successMessage", "Sinh viên đã được lưu thành công!");
        return "redirect:/students";
    }

    // 4. Xử lý chuyển trạng thái đồng thời
    @PostMapping("/batch-update-status")
    public String updateStatuses(@RequestParam("studentIds") String studentIdsString,
                                 @RequestParam("newStatus") StudentStatus newStatus,
                                 RedirectAttributes redirectAttributes) {
        try {
            List<Long> studentIds = Arrays.stream(studentIdsString.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Long::valueOf)
                    .collect(Collectors.toList());

            if (!studentIds.isEmpty()) {
                int updatedCount = studentService.updateStatuses(studentIds, newStatus);
                redirectAttributes.addFlashAttribute("successMessage",
                        "Đã cập nhật trạng thái cho " + updatedCount + " sinh viên.");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng chọn ít nhất một sinh viên.");
            }
        } catch (NumberFormatException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi định dạng ID sinh viên.");
        }
        return "redirect:/students";
    }

}
