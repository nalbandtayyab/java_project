package com.sms.dao;

import com.sms.model.Admin;

import java.util.Optional;

/**
 * Plain JDBC data access contract for the admins table.
 */
public interface AdminDao {

    Optional<Admin> findByUsername(String username);
}
