package com.sms.service;

import com.sms.dao.AdminDao;
import com.sms.domain.Admin;
import com.sms.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * Seeds the first admin account on startup from environment variables so no
 * admin password is ever committed in code or SQL migrations.
 */
public class AdminBootstrap {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);
    private static final int MIN_PROD_PASSWORD_LENGTH = 12;

    private final AdminDao adminDao;
    private final PasswordUtil passwordUtil;
    private final String bootstrapUsername;
    private final String bootstrapPassword;
    private final boolean prodProfile;

    public AdminBootstrap(AdminDao adminDao, PasswordUtil passwordUtil,
                          String bootstrapUsername, String bootstrapPassword,
                          boolean prodProfile) {
        this.adminDao = Objects.requireNonNull(adminDao, "adminDao must not be null");
        this.passwordUtil = Objects.requireNonNull(passwordUtil, "passwordUtil must not be null");
        this.bootstrapUsername = bootstrapUsername;
        this.bootstrapPassword = bootstrapPassword;
        this.prodProfile = prodProfile;
    }

    public void initialize() {
        if (adminDao.existsAny()) {
            log.info("Admin account already present; skipping bootstrap.");
            return;
        }

        boolean missingUser = bootstrapUsername == null || bootstrapUsername.isBlank();
        boolean missingPass = bootstrapPassword == null || bootstrapPassword.isBlank();

        if (missingUser || missingPass) {
            if (prodProfile) {
                throw new IllegalStateException(
                        "ADMIN_BOOTSTRAP_USERNAME and ADMIN_BOOTSTRAP_PASSWORD must be set in prod when no admin exists.");
            }
            log.warn("No admin account exists and ADMIN_BOOTSTRAP_USERNAME/PASSWORD are not set. Admin login will fail until configured.");
            return;
        }

        if (prodProfile && bootstrapPassword.length() < MIN_PROD_PASSWORD_LENGTH) {
            throw new IllegalStateException(
                    "ADMIN_BOOTSTRAP_PASSWORD must be at least " + MIN_PROD_PASSWORD_LENGTH + " characters in prod.");
        }

        Admin admin = new Admin();
        admin.setUsername(bootstrapUsername.trim());
        admin.setPasswordHash(passwordUtil.hash(bootstrapPassword));
        adminDao.insert(admin);
        log.info("Bootstrapped initial admin account '{}'.", admin.getUsername());
    }
}
