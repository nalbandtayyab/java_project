package com.sms.controller;

import com.sms.model.Attendance;
import com.sms.model.Student;
import com.sms.service.AttendanceService;
import com.sms.service.StudentService;
import com.sms.util.NotFoundException;
import com.sms.util.SessionKeys;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Handles subject-wise daily attendance for Admin marking/reporting and Student self-view.
 */
@Controller
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final StudentService studentService;

    public AttendanceController(AttendanceService attendanceService, StudentService studentService) {
        this.attendanceService = attendanceService;
        this.studentService = studentService;
    }

    @GetMapping("/admin/attendance")
    public String adminList(@RequestParam(name = "date", defaultValue = "") String dateRaw,
                            @RequestParam(name = "subject", defaultValue = "") String subject,
                            @RequestParam(name = "course", defaultValue = "") String course,
                            Model model) {
        LocalDate filterDate = parseOptionalDate(dateRaw);
        String cleanSubject = subject == null ? "" : subject.trim();
        String cleanCourse = course == null ? "" : course.trim();

        List<com.sms.model.AttendanceSummary> byCourse = attendanceService.getByCourseSummary();
        List<com.sms.model.AttendanceSummary> perStudent = attendanceService.getPerStudentSummary(cleanCourse);

        java.util.Map<String, List<com.sms.model.AttendanceSummary>> studentsByCourse = new java.util.LinkedHashMap<>();
        for (com.sms.model.AttendanceSummary c : byCourse) {
            if (cleanCourse.isEmpty() || cleanCourse.equals(c.getLabel())) {
                studentsByCourse.put(c.getLabel(), new ArrayList<>());
            }
        }
        for (com.sms.model.AttendanceSummary s : perStudent) {
            studentsByCourse.computeIfAbsent(s.getCourse(), k -> new ArrayList<>()).add(s);
        }

        model.addAttribute("overall", attendanceService.getOverallSummary());
        model.addAttribute("byCourse", byCourse);
        model.addAttribute("studentsByCourse", studentsByCourse);
        model.addAttribute("records", attendanceService.findFiltered(filterDate, cleanSubject, cleanCourse, null));
        model.addAttribute("subjects", attendanceService.getDistinctSubjects());
        model.addAttribute("courses", studentService.countByCourse().keySet());
        model.addAttribute("date", filterDate == null ? "" : filterDate.toString());
        model.addAttribute("subject", cleanSubject);
        model.addAttribute("course", cleanCourse);
        return "admin/attendance";
    }

    @GetMapping("/admin/attendance/mark")
    public String showMarkForm(@RequestParam(name = "date", defaultValue = "") String dateRaw,
                               @RequestParam(name = "course", defaultValue = "") String course,
                               @RequestParam(name = "subject", defaultValue = "") String subject,
                               Model model) {
        LocalDate targetDate = parseOptionalDate(dateRaw);
        if (targetDate == null) {
            targetDate = LocalDate.now();
        }
        String cleanCourse = course == null ? "" : course.trim();
        String cleanSubject = subject == null ? "" : subject.trim();

        List<Student> students = cleanCourse.isEmpty()
                ? studentService.listAll()
                : studentService.search(null, cleanCourse, "name", "asc", 1, 100);
        students.forEach(s -> {
            s.setPasswordHash(null);
            s.setPassword(null);
        });

        Map<Integer, Attendance> existing = cleanSubject.isEmpty()
                ? Map.of()
                : attendanceService.findMapByDateAndSubject(targetDate, cleanSubject);

        model.addAttribute("students", students);
        model.addAttribute("existingMap", existing);
        model.addAttribute("courses", studentService.countByCourse().keySet());
        model.addAttribute("subjects", attendanceService.getDistinctSubjects());
        model.addAttribute("targetDate", targetDate.toString());
        model.addAttribute("course", cleanCourse);
        model.addAttribute("subject", cleanSubject);
        return "admin/attendanceMark";
    }

    @PostMapping("/admin/attendance/mark")
    public String saveMarkForm(@RequestParam(name = "date") String dateRaw,
                               @RequestParam(name = "course", defaultValue = "") String course,
                               @RequestParam(name = "subject") String subject,
                               @RequestParam(name = "studentIds", required = false) List<Integer> studentIds,
                               HttpServletRequest request,
                               RedirectAttributes redirectAttributes) {
        LocalDate targetDate = parseOptionalDate(dateRaw);
        String cleanCourse = course == null ? "" : course.trim();
        String cleanSubject = subject == null ? "" : subject.trim();
        if (targetDate == null || cleanSubject.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Date and subject are required.");
            return "redirect:/admin/attendance/mark?date=" + (dateRaw == null ? "" : dateRaw);
        }

        List<Attendance> entries = new ArrayList<>();
        if (studentIds != null) {
            for (Integer studentId : studentIds) {
                String status = request.getParameter("status_" + studentId);
                if (status == null || status.isBlank()) {
                    continue;
                }
                String remarks = request.getParameter("remarks_" + studentId);
                Attendance entry = new Attendance();
                entry.setStudentId(studentId);
                entry.setStatus(status.trim());
                entry.setRemarks(remarks);
                entries.add(entry);
            }
        }

        try {
            attendanceService.saveBatch(targetDate, cleanSubject, entries);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Saved attendance for " + entries.size() + " student(s) in " + cleanSubject + ".");
            return "redirect:/admin/attendance?date=" + targetDate
                    + "&subject=" + java.net.URLEncoder.encode(cleanSubject, java.nio.charset.StandardCharsets.UTF_8)
                    + (cleanCourse.isEmpty() ? "" : "&course=" + java.net.URLEncoder.encode(cleanCourse, java.nio.charset.StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/attendance/mark?date=" + targetDate;
        }
    }

    @PostMapping("/admin/attendance/{id}/delete")
    public String deleteEntry(@PathVariable("id") int id, RedirectAttributes redirectAttributes) {
        if (!attendanceService.delete(id)) {
            throw new NotFoundException("Attendance record not found.");
        }
        redirectAttributes.addFlashAttribute("successMessage", "Attendance entry deleted.");
        return "redirect:/admin/attendance";
    }

    @GetMapping("/student/attendance")
    public String studentAttendance(@RequestParam(name = "subject", defaultValue = "") String subject,
                                    HttpSession session,
                                    Model model) {
        Object rawId = session.getAttribute(SessionKeys.USER_ID);
        if (!(rawId instanceof Integer studentId)) {
            throw new IllegalStateException("Authenticated student ID missing from session.");
        }
        String cleanSubject = subject == null ? "" : subject.trim();
        List<Attendance> records = attendanceService.findForStudent(studentId, cleanSubject);
        java.util.Map<String, java.util.Map<String, List<Attendance>>> recordsByCourse =
                new java.util.LinkedHashMap<>();
        for (Attendance rec : records) {
            String courseKey = (rec.getStudentCourse() == null || rec.getStudentCourse().isBlank())
                    ? "General" : rec.getStudentCourse();
            recordsByCourse
                    .computeIfAbsent(courseKey, k -> new java.util.LinkedHashMap<>())
                    .computeIfAbsent(rec.getSubject(), k -> new ArrayList<>())
                    .add(rec);
        }

        model.addAttribute("overall", attendanceService.getStudentSummary(studentId));
        model.addAttribute("bySubject", attendanceService.getSubjectBreakdownForStudent(studentId));
        model.addAttribute("records", records);
        model.addAttribute("recordsByCourse", recordsByCourse);
        model.addAttribute("subject", cleanSubject);
        return "student/attendance";
    }

    private LocalDate parseOptionalDate(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
