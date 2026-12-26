package com.sms.controller;

import com.sms.model.Student;
import com.sms.service.DuplicateException;
import com.sms.service.StudentService;
import com.sms.util.CsrfUtil;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Handles the root redirect and public student self-registration.
 * Login and logout are handled by LoginServlet and LogoutServlet.
 */
@Controller
public class AuthController {

    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_PASSWORD_LENGTH = 72;

    private final StudentService studentService;

    public AuthController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/register")
    public String showRegisterForm(HttpSession session, Model model) {
        CsrfUtil.ensureToken(session);
        model.addAttribute("student", new Student());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("student") Student student,
                           BindingResult bindingResult) {
        validateNewPassword(student.getPassword(), bindingResult);

        if (bindingResult.hasErrors()) {
            student.setPassword(null);
            return "register";
        }

        try {
            studentService.register(student);
            return "redirect:/login?registered=1";
        } catch (DuplicateException e) {
            bindingResult.rejectValue(e.getField(), "duplicate", e.getMessage());
            student.setPassword(null);
            return "register";
        }
    }

    private void validateNewPassword(String password, BindingResult bindingResult) {
        if (password == null || password.isBlank()) {
            bindingResult.rejectValue("password", "required", "Password is required.");
        } else if (password.length() < MIN_PASSWORD_LENGTH || password.length() > MAX_PASSWORD_LENGTH) {
            bindingResult.rejectValue("password", "length",
                    "Password must be between " + MIN_PASSWORD_LENGTH + " and " + MAX_PASSWORD_LENGTH + " characters.");
        }
    }
}
