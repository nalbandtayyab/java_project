package com.sms.service;

import com.sms.dao.StudentDao;
import com.sms.model.Student;
import com.sms.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentServiceTest {

    private InMemoryStudentDao dao;
    private StudentService service;

    @BeforeEach
    void setUp() {
        dao = new InMemoryStudentDao();
        service = new StudentService(dao);
    }

    @Test
    void registerHashesPasswordAndAssignsId() {
        Student student = makeStudent("aarav01", "aarav@example.edu", "Password@123");
        int id = service.register(student);

        Student saved = dao.findById(id).orElseThrow();
        assertNull(student.getPassword());
        assertTrue(PasswordUtil.verify("Password@123", saved.getPasswordHash()));
        assertNotEquals("Password@123", saved.getPasswordHash());
    }

    @Test
    void registerRejectsDuplicateUsername() {
        service.register(makeStudent("aarav01", "aarav@example.edu", "Password@123"));

        DuplicateException ex = assertThrows(DuplicateException.class, () ->
                service.register(makeStudent("AARAV01", "other@example.edu", "Password@123")));
        assertEquals("username", ex.getField());
    }

    @Test
    void registerRejectsDuplicateEmail() {
        service.register(makeStudent("aarav01", "aarav@example.edu", "Password@123"));

        DuplicateException ex = assertThrows(DuplicateException.class, () ->
                service.register(makeStudent("rohan02", "AARAV@example.edu", "Password@123")));
        assertEquals("email", ex.getField());
    }

    @Test
    void adminUpdateKeepsExistingHashWhenPasswordBlank() {
        int id = service.register(makeStudent("aarav01", "aarav@example.edu", "Original@123"));
        String originalHash = dao.findById(id).orElseThrow().getPasswordHash();

        Student edit = makeStudent("aarav01", "aarav@example.edu", "   ");
        edit.setStudentId(id);
        edit.setCourse("M.Tech AI");

        assertTrue(service.adminUpdate(edit));
        Student updated = dao.findById(id).orElseThrow();
        assertEquals("M.Tech AI", updated.getCourse());
        assertEquals(originalHash, updated.getPasswordHash());
        assertTrue(PasswordUtil.verify("Original@123", updated.getPasswordHash()));
    }

    @Test
    void adminUpdateRehashesWhenNewPasswordProvided() {
        int id = service.register(makeStudent("aarav01", "aarav@example.edu", "Original@123"));
        String originalHash = dao.findById(id).orElseThrow().getPasswordHash();

        Student edit = makeStudent("aarav01", "aarav@example.edu", "NewPass@456");
        edit.setStudentId(id);

        assertTrue(service.adminUpdate(edit));
        Student updated = dao.findById(id).orElseThrow();
        assertNotEquals(originalHash, updated.getPasswordHash());
        assertFalse(PasswordUtil.verify("Original@123", updated.getPasswordHash()));
        assertTrue(PasswordUtil.verify("NewPass@456", updated.getPasswordHash()));
    }

    @Test
    void adminUpdateRejectsAnotherStudentsUsernameOrEmail() {
        service.register(makeStudent("aarav01", "aarav@example.edu", "Password@123"));
        int secondId = service.register(makeStudent("rohan02", "rohan@example.edu", "Password@123"));

        Student dupUsername = makeStudent("aarav01", "rohan@example.edu", "");
        dupUsername.setStudentId(secondId);
        assertEquals("username", assertThrows(DuplicateException.class, () -> service.adminUpdate(dupUsername)).getField());

        Student dupEmail = makeStudent("rohan02", "aarav@example.edu", "");
        dupEmail.setStudentId(secondId);
        assertEquals("email", assertThrows(DuplicateException.class, () -> service.adminUpdate(dupEmail)).getField());
    }

    @Test
    void updateContactChangesOnlyMobileAndAddress() {
        int id = service.register(makeStudent("aarav01", "aarav@example.edu", "Password@123"));
        assertTrue(service.updateContact(id, " 9998887776 ", " 99 New Street "));

        Student updated = dao.findById(id).orElseThrow();
        assertEquals("9998887776", updated.getMobile());
        assertEquals("99 New Street", updated.getAddress());
        assertEquals("B.Tech CS", updated.getCourse());
    }

    private Student makeStudent(String username, String email, String password) {
        Student s = new Student();
        s.setName("Test Student");
        s.setAge(20);
        s.setGender("Male");
        s.setEmail(email);
        s.setMobile("9876543210");
        s.setCourse("B.Tech CS");
        s.setAddress("12 Main Road");
        s.setUsername(username);
        s.setPassword(password);
        return s;
    }

    static class InMemoryStudentDao implements StudentDao {
        private final Map<Integer, Student> store = new LinkedHashMap<>();
        private int nextId = 1;

        @Override
        public List<Student> findAll() {
            List<Student> list = new ArrayList<>();
            for (Student s : store.values()) {
                list.add(copy(s));
            }
            return list;
        }

        @Override
        public Optional<Student> findById(int studentId) {
            Student found = store.get(studentId);
            return found == null ? Optional.empty() : Optional.of(copy(found));
        }

        @Override
        public Optional<Student> findByUsername(String username) {
            return store.values().stream()
                    .filter(s -> s.getUsername().equalsIgnoreCase(username))
                    .map(this::copy)
                    .findFirst();
        }

        @Override
        public int insert(Student student) {
            int id = nextId++;
            student.setStudentId(id);
            store.put(id, copy(student));
            return id;
        }

        @Override
        public boolean update(Student student) {
            Student existing = store.get(student.getStudentId());
            if (existing == null) {
                return false;
            }
            Student updated = copy(student);
            if (student.getPasswordHash() == null || student.getPasswordHash().isBlank()) {
                updated.setPasswordHash(existing.getPasswordHash());
            }
            store.put(student.getStudentId(), updated);
            return true;
        }

        @Override
        public boolean updateContact(int studentId, String mobile, String address) {
            Student existing = store.get(studentId);
            if (existing == null) {
                return false;
            }
            existing.setMobile(mobile);
            existing.setAddress(address);
            return true;
        }

        @Override
        public boolean delete(int studentId) {
            return store.remove(studentId) != null;
        }

        @Override
        public boolean existsByUsername(String username) {
            return store.values().stream().anyMatch(s -> s.getUsername().equalsIgnoreCase(username));
        }

        @Override
        public boolean existsByEmail(String email) {
            return store.values().stream().anyMatch(s -> s.getEmail().equalsIgnoreCase(email));
        }

        @Override
        public List<Student> search(String query, String course, String sortBy, String sortDir, int page, int size) {
            List<Student> filtered = filterStudents(query, course);
            Comparator<Student> comparator = switch (sortBy == null ? "id" : sortBy.toLowerCase(Locale.ROOT)) {
                case "name" -> Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER);
                case "course" -> Comparator.comparing(Student::getCourse, String.CASE_INSENSITIVE_ORDER);
                case "email" -> Comparator.comparing(Student::getEmail, String.CASE_INSENSITIVE_ORDER);
                case "mobile" -> Comparator.comparing(Student::getMobile);
                case "age" -> Comparator.comparingInt(Student::getAge);
                default -> Comparator.comparingInt(Student::getStudentId);
            };
            if ("desc".equalsIgnoreCase(sortDir)) {
                comparator = comparator.reversed();
            }
            filtered.sort(comparator);
            int safeSize = Math.max(1, size);
            int start = Math.min((Math.max(1, page) - 1) * safeSize, filtered.size());
            int end = Math.min(start + safeSize, filtered.size());
            return new ArrayList<>(filtered.subList(start, end));
        }

        @Override
        public int count(String query, String course) {
            return filterStudents(query, course).size();
        }

        @Override
        public Map<String, Integer> countByCourse() {
            Map<String, Integer> counts = new LinkedHashMap<>();
            for (Student s : store.values()) {
                counts.merge(s.getCourse(), 1, Integer::sum);
            }
            return counts;
        }

        @Override
        public Map<String, Integer> countByGender() {
            Map<String, Integer> counts = new LinkedHashMap<>();
            for (Student s : store.values()) {
                counts.merge(s.getGender(), 1, Integer::sum);
            }
            return counts;
        }

        @Override
        public List<Student> findRecent(int limit) {
            List<Student> all = findAll();
            all.sort(Comparator.comparingInt(Student::getStudentId).reversed());
            return new ArrayList<>(all.subList(0, Math.min(Math.max(1, limit), all.size())));
        }

        private List<Student> filterStudents(String query, String course) {
            String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
            String c = course == null ? "" : course.trim();
            List<Student> result = new ArrayList<>();
            for (Student s : store.values()) {
                boolean matchesQuery = q.isEmpty()
                        || s.getName().toLowerCase(Locale.ROOT).contains(q)
                        || s.getEmail().toLowerCase(Locale.ROOT).contains(q)
                        || s.getCourse().toLowerCase(Locale.ROOT).contains(q);
                boolean matchesCourse = c.isEmpty() || s.getCourse().equals(c);
                if (matchesQuery && matchesCourse) {
                    result.add(copy(s));
                }
            }
            return result;
        }

        private Student copy(Student src) {
            Student dst = new Student();
            dst.setStudentId(src.getStudentId());
            dst.setName(src.getName());
            dst.setAge(src.getAge());
            dst.setGender(src.getGender());
            dst.setEmail(src.getEmail());
            dst.setMobile(src.getMobile());
            dst.setCourse(src.getCourse());
            dst.setAddress(src.getAddress());
            dst.setUsername(src.getUsername());
            dst.setPasswordHash(src.getPasswordHash());
            return dst;
        }
    }
}
