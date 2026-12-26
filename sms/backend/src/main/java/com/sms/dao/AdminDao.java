package com.sms.dao;

import com.sms.domain.Admin;

import java.util.Optional;

/**
 * Plain JDBC data access contract for admins.
 */
public interface AdminDao {

    Optional<Admin> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsAny();

    int insert(Admin admin);

    boolean updatePasswordHash(int adminId, String passwordHash);
}
