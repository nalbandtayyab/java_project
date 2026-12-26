package com.sms.controller;

import com.sms.model.Student;
import com.sms.service.AttendanceService;
import com.sms.service.DuplicateException;
import com.sms.service.StudentService;
import com.sms.util.NotFoundException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Admin dashboard and student CRUD endpoints under /admin/**.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_PASSWORD_LENGTH = 72;
    private static final int PAGE_SIZE = 10;
    private static final Set<String> ALLOWED_SORTS = Set.of("id", "name", "course", "email", "mobile", "age", "created");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final StudentService studentService;
    private final AttendanceService attendanceService;

    public AdminController(StudentService studentService, AttendanceService attendanceService) {
        this.studentService = studentService;
        this.attendanceService = attendanceService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        int totalStudents = studentService.count(null, null);
        Map<String, Integer> courseCounts = studentService.countByCourse();
        Map<String, Integer> genderCounts = studentService.countByGender();
        List<Student> recentStudents = studentService.findRecent(5);
        recentStudents.forEach(this::sanitizeForView);

        String newestDate = "—";
        if (!recentStudents.isEmpty() && recentStudents.get(0).getCreatedAt() != null) {
            newestDate = recentStudents.get(0).getCreatedAt().format(DATE_FORMAT);
        }

        int maxCourseCount = courseCounts.values().stream().mapToInt(Integer::intValue).max().orElse(0);

        model.addAttribute("totalStudents", totalStudents);
        model.addAttribute("totalCourses", courseCounts.size());
        model.addAttribute("newestDate", newestDate);
        model.addAttribute("courseCounts", courseCounts);
        model.addAttribute("maxCourseCount", maxCourseCount);
        model.addAttribute("genderCounts", genderCounts);
        model.addAttribute("recentStudents", recentStudents);
        model.addAttribute("attendanceOverall", attendanceService.getOverallSummary());
        model.addAttribute("attendanceByCourse", attendanceService.getByCourseSummary());
        return "admin/dashboard";
    }

    @GetMapping("/technologies")
    public String technologies() {
        return "admin/technologies";
    }

    @GetMapping("/students")
    public String listStudents(@RequestParam(name = "q", defaultValue = "") String q,
                               @RequestParam(name = "course", defaultValue = "") String course,
                               @RequestParam(name = "sort", defaultValue = "id") String sort,
                               @RequestParam(name = "dir", defaultValue = "asc") String dir,
                               @RequestParam(name = "page", defaultValue = "1") int page,
                               Model model) {
        String cleanQuery = q == null ? "" : q.trim();
        String cleanCourse = course == null ? "" : course.trim();
        String normalizedSort = normalizeSort(sort);
        String normalizedDir = "desc".equalsIgnoreCase(dir) ? "desc" : "asc";

        int totalCount = studentService.count(cleanQuery, cleanCourse);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalCount / PAGE_SIZE));
        int currentPage = Math.max(1, Math.min(page, totalPages));

        List<Student> students = studentService.search(
                cleanQuery, cleanCourse, normalizedSort, normalizedDir, currentPage, PAGE_SIZE);
        students.forEach(this::sanitizeForView);

        int startItem = totalCount == 0 ? 0 : (currentPage - 1) * PAGE_SIZE + 1;
        int endItem = Math.min(currentPage * PAGE_SIZE, totalCount);

        model.addAttribute("students", students);
        model.addAttribute("courses", studentService.countByCourse().keySet());
        model.addAttribute("q", cleanQuery);
        model.addAttribute("course", cleanCourse);
        model.addAttribute("sort", normalizedSort);
        model.addAttribute("dir", normalizedDir);
        model.addAttribute("page", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("startItem", startItem);
        model.addAttribute("endItem", endItem);
        return "admin/students";
    }

    @GetMapping("/students/{id}")
    public String viewStudent(@PathVariable("id") int id, Model model) {
        Student student = findStudentOrThrow(id);
        sanitizeForView(student);
        model.addAttribute("student", student);
        return "admin/studentDetail";
    }

    @GetMapping("/students/add")
    public String showAddForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("mode", "add");
        return "admin/studentForm";
    }

    @PostMapping("/students/add")
    public String addStudent(@Valid @ModelAttribute("student") Student student,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        validateRequiredPassword(student.getPassword(), bindingResult);

        if (bindingResult.hasErrors()) {
            sanitizeForView(student);
            model.addAttribute("mode", "add");
            return "admin/studentForm";
        }

        try {
            studentService.adminAdd(student);
            redirectAttributes.addFlashAttribute("successMessage", "Student added successfully.");
            return "redirect:/admin/students";
        } catch (DuplicateException e) {
            bindingResult.rejectValue(e.getField(), "duplicate", e.getMessage());
            sanitizeForView(student);
            model.addAttribute("mode", "add");
            return "admin/studentForm";
        }
    }

    @GetMapping("/students/{id}/edit")
    public String showEditForm(@PathVariable("id") int id, Model model) {
        Student student = findStudentOrThrow(id);
        sanitizeForView(student);
        model.addAttribute("student", student);
        model.addAttribute("mode", "edit");
        return "admin/studentForm";
    }

    @PostMapping("/students/{id}/edit")
    public String updateStudent(@PathVariable("id") int id,
                                @Valid @ModelAttribute("student") Student student,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        // Always bind the target ID from the path variable rather than trusting form fields.
        student.setStudentId(id);
        validateOptionalPassword(student.getPassword(), bindingResult);

        if (bindingResult.hasErrors()) {
            sanitizeForView(student);
            model.addAttribute("mode", "edit");
            return "admin/studentForm";
        }

        try {
            boolean updated = studentService.adminUpdate(student);
            if (!updated) {
                throw new NotFoundException("Student not found.");
            }
            redirectAttributes.addFlashAttribute("successMessage", "Student updated successfully.");
            return "redirect:/admin/students";
        } catch (DuplicateException e) {
            bindingResult.rejectValue(e.getField(), "duplicate", e.getMessage());
            sanitizeForView(student);
            model.addAttribute("mode", "edit");
            return "admin/studentForm";
        }
    }

    @PostMapping("/students/{id}/delete")
    public String deleteStudent(@PathVariable("id") int id,
                                RedirectAttributes redirectAttributes) {
        boolean deleted = studentService.delete(id);
        if (!deleted) {
            throw new NotFoundException("Student not found.");
        }
        redirectAttributes.addFlashAttribute("successMessage", "Student deleted successfully.");
        return "redirect:/admin/students";
    }

    private Student findStudentOrThrow(int id) {
        return studentService.getById(id)
                .orElseThrow(() -> new NotFoundException("Student not found."));
    }

    private void sanitizeForView(Student student) {
        student.setPasswordHash(null);
        student.setPassword(null);
    }

    private String normalizeSort(String sort) {
        if (sort == null) {
            return "id";
        }
        String candidate = sort.trim().toLowerCase(Locale.ROOT);
        return ALLOWED_SORTS.contains(candidate) ? candidate : "id";
    }

    private void validateRequiredPassword(String password, BindingResult bindingResult) {
        if (password == null || password.isBlank()) {
            bindingResult.rejectValue("password", "required", "Password is required.");
        } else if (password.length() < MIN_PASSWORD_LENGTH || password.length() > MAX_PASSWORD_LENGTH) {
            bindingResult.rejectValue("password", "length",
                    "Password must be between " + MIN_PASSWORD_LENGTH + " and " + MAX_PASSWORD_LENGTH + " characters.");
        }
    }

    private void validateOptionalPassword(String password, BindingResult bindingResult) {
        if (password == null || password.isEmpty()) {
            return;
        }
        if (password.isBlank() || password.length() < MIN_PASSWORD_LENGTH || password.length() > MAX_PASSWORD_LENGTH) {
            bindingResult.rejectValue("password", "length",
                    "New password must be between " + MIN_PASSWORD_LENGTH + " and " + MAX_PASSWORD_LENGTH + " characters.");
        }
    }
}
