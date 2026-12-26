package com.sms.controller;

import com.sms.model.ContactForm;
import com.sms.model.Student;
import com.sms.service.AttendanceService;
import com.sms.service.StudentService;
import com.sms.util.NotFoundException;
import com.sms.util.SessionKeys;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Student self-service endpoints under /student/**.
 * Always resolves the current student solely from HttpSession (never from request params).
 */
@Controller
@RequestMapping("/student")
public class StudentController {

    private final StudentService studentService;
    private final AttendanceService attendanceService;

    public StudentController(StudentService studentService, AttendanceService attendanceService) {
        this.studentService = studentService;
        this.attendanceService = attendanceService;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Student student = loadCurrentStudent(session);
        int studentId = student.getStudentId();
        model.addAttribute("student", student);
        model.addAttribute("attendanceOverall", attendanceService.getStudentSummary(studentId));
        model.addAttribute("attendanceBySubject", attendanceService.getSubjectBreakdownForStudent(studentId));
        return "student/dashboard";
    }

    @GetMapping("/profile")
    public String viewProfile(HttpSession session, Model model) {
        Student student = loadCurrentStudent(session);
        model.addAttribute("student", student);
        return "student/profile";
    }

    @GetMapping("/profile/edit")
    public String showEditProfile(HttpSession session, Model model) {
        Student student = loadCurrentStudent(session);
        ContactForm contactForm = new ContactForm();
        contactForm.setMobile(student.getMobile());
        contactForm.setAddress(student.getAddress());

        model.addAttribute("student", student);
        model.addAttribute("contactForm", contactForm);
        return "student/editProfile";
    }

    @PostMapping("/profile/edit")
    public String updateProfile(@Valid @ModelAttribute("contactForm") ContactForm contactForm,
                                BindingResult bindingResult,
                                HttpSession session,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        int studentId = requireSessionUserId(session);

        if (bindingResult.hasErrors()) {
            Student student = loadCurrentStudent(session);
            model.addAttribute("student", student);
            return "student/editProfile";
        }

        boolean updated = studentService.updateContact(
                studentId, contactForm.getMobile(), contactForm.getAddress());
        if (!updated) {
            throw new NotFoundException("Student profile not found.");
        }

        redirectAttributes.addFlashAttribute("successMessage", "Contact details updated successfully.");
        return "redirect:/student/profile";
    }

    private Student loadCurrentStudent(HttpSession session) {
        int studentId = requireSessionUserId(session);
        Student student = studentService.getOwnProfile(studentId)
                .orElseThrow(() -> new NotFoundException("Student profile not found."));
        student.setPasswordHash(null);
        student.setPassword(null);
        return student;
    }

    private int requireSessionUserId(HttpSession session) {
        Object rawId = session.getAttribute(SessionKeys.USER_ID);
        if (rawId instanceof Integer id) {
            return id;
        }
        throw new IllegalStateException("Authenticated student ID is missing from session.");
    }
}
