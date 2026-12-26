package com.sms.dao;

import com.sms.model.Student;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Plain JDBC data access contract for the students table.
 */
public interface StudentDao {

    List<Student> findAll();

    Optional<Student> findById(int studentId);

    Optional<Student> findByUsername(String username);

    /**
     * Inserts a new student row and returns the auto-generated student_id.
     */
    int insert(Student student);

    /**
     * Updates a student record for admin editing.
     * Leaves password_hash unchanged when student.getPasswordHash() is null or blank.
     */
    boolean update(Student student);

    /**
     * Updates only mobile and address for self-service student profile edits.
     */
    boolean updateContact(int studentId, String mobile, String address);

    boolean delete(int studentId);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<Student> search(String query, String course, String sortBy, String sortDir, int page, int size);

    int count(String query, String course);

    Map<String, Integer> countByCourse();

    Map<String, Integer> countByGender();

    List<Student> findRecent(int limit);
}
