package com.sms.dao;

import com.sms.domain.PageRequest;
import com.sms.domain.Student;

import java.sql.Connection;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Plain JDBC data access contract for students.
 * Connection-accepting overloads participate in TransactionRunner transactions.
 */
public interface StudentDao {

    Optional<Student> findById(int studentId);

    Optional<Student> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByUsername(String username, int excludeId);

    boolean existsByEmail(String email);

    boolean existsByEmail(String email, int excludeId);

    List<Student> search(PageRequest request);

    int count(String q, String course);

    int insert(Student student);

    int insert(Connection conn, Student student);

    /**
     * Admin update; preserves password_hash when student.getPasswordHash() is null or blank.
     */
    boolean update(Student student);

    boolean update(Connection conn, Student student);

    boolean updateContact(int studentId, String mobile, String address);

    boolean updateContact(Connection conn, int studentId, String mobile, String address);

    boolean delete(int studentId);

    boolean delete(Connection conn, int studentId);

    int countAll();

    Map<String, Integer> countByCourse();

    Map<String, Integer> countByGender();

    List<Student> findRecent(int limit);

    List<String> distinctCourses();

    Optional<OffsetDateTime> latestCreatedAt();
}
