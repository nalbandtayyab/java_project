package com.sms.web;

import com.sms.domain.Gender;
import com.sms.domain.Student;
import com.sms.service.StudentService.StudentWriteCommand;
import com.sms.web.dto.ProfileResponse;
import com.sms.web.dto.RegisterRequest;
import com.sms.web.dto.StudentCreateRequest;
import com.sms.web.dto.StudentResponse;
import com.sms.web.dto.StudentSummary;
import com.sms.web.dto.StudentUpdateRequest;

/**
 * Plain mapper translating between REST DTOs, service commands, and domain entities.
 * Handles canonical Gender formatting so passwordHash is never exposed.
 */
public final class StudentMapper {

    private StudentMapper() {
    }

    public static StudentWriteCommand toCommand(RegisterRequest req) {
        return new StudentWriteCommand(
                req.name(), req.age(), canonicalGender(req.gender()), req.email(),
                req.mobile(), req.course(), req.address(), req.username(), req.password()
        );
    }

    public static StudentWriteCommand toCommand(StudentCreateRequest req) {
        return new StudentWriteCommand(
                req.name(), req.age(), canonicalGender(req.gender()), req.email(),
                req.mobile(), req.course(), req.address(), req.username(), req.password()
        );
    }

    public static StudentWriteCommand toCommand(StudentUpdateRequest req) {
        return new StudentWriteCommand(
                req.name(), req.age(), canonicalGender(req.gender()), req.email(),
                req.mobile(), req.course(), req.address(), req.username(), req.password()
        );
    }

    public static StudentResponse toResponse(Student student) {
        return new StudentResponse(
                student.getStudentId(),
                student.getName(),
                student.getAge(),
                student.getGender() == null ? "" : student.getGender().getLabel(),
                student.getEmail(),
                student.getMobile(),
                student.getCourse(),
                student.getAddress(),
                student.getUsername(),
                student.getCreatedAt(),
                student.getUpdatedAt()
        );
    }

    public static StudentSummary toSummary(Student student) {
        return new StudentSummary(
                student.getStudentId(),
                student.getName(),
                student.getCourse(),
                student.getEmail(),
                student.getMobile(),
                student.getAge(),
                student.getGender() == null ? "" : student.getGender().getLabel(),
                student.getCreatedAt()
        );
    }

    public static ProfileResponse toProfile(Student student) {
        return new ProfileResponse(
                student.getStudentId(),
                student.getName(),
                student.getAge(),
                student.getGender() == null ? "" : student.getGender().getLabel(),
                student.getEmail(),
                student.getMobile(),
                student.getCourse(),
                student.getAddress(),
                student.getUsername(),
                student.getCreatedAt(),
                student.getUpdatedAt()
        );
    }

    private static String canonicalGender(String raw) {
        Gender gender = Gender.fromLabel(raw);
        return gender == null ? raw : gender.getLabel();
    }
}
