package com.sms.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sms.dao.AdminDao;
import com.sms.dao.AdminDaoImpl;
import com.sms.dao.AttendanceDao;
import com.sms.dao.AttendanceDaoImpl;
import com.sms.dao.AuditDao;
import com.sms.dao.AuditDaoImpl;
import com.sms.dao.StudentDao;
import com.sms.dao.StudentDaoImpl;
import com.sms.dao.TransactionRunner;
import com.sms.security.ClientIpResolver;
import com.sms.security.CsrfTokenService;
import com.sms.security.LoginRateLimiter;
import com.sms.security.OriginValidator;
import com.sms.security.RegistrationRateLimiter;
import com.sms.service.AdminBootstrap;
import com.sms.service.AttendanceService;
import com.sms.service.AuditService;
import com.sms.service.AuthService;
import com.sms.service.StatsService;
import com.sms.service.StudentService;
import com.sms.service.StudentValidator;
import com.sms.util.JsonResponses;
import com.sms.util.PasswordUtil;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

import javax.sql.DataSource;
import java.time.Clock;
import java.time.Duration;
import java.util.List;

/**
 * Spring root context configuration. Declares every DAO, security helper, and service
 * explicitly using constructor injection. No secrets carry hardcoded defaults.
 */
@Configuration
public class AppConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public AppSettings appSettings(Environment env) {
        boolean prod = env.acceptsProfiles(Profiles.of("prod"));

        String dbUrl = env.getProperty("DB_URL",
                prod ? null : "jdbc:mysql://localhost:3306/student_management?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8");
        String dbUser = env.getProperty("DB_USER", prod ? null : "root");
        // No default for secrets in any profile.
        String dbPassword = env.getProperty("DB_PASSWORD");

        boolean cookieSecure = Boolean.parseBoolean(env.getProperty("COOKIE_SECURE", "false"));
        boolean trustProxy = Boolean.parseBoolean(env.getProperty("TRUST_PROXY", "false"));
        List<String> allowedOrigins = AppSettings.parseOrigins(
                env.getProperty("ALLOWED_ORIGINS", prod ? "" : "http://localhost:5173"));

        int poolMax = parseIntEnv(env, "DB_POOL_MAX_SIZE", 10);
        int poolMin = parseIntEnv(env, "DB_POOL_MIN_IDLE", 2);
        int bcryptCost = parseIntEnv(env, "BCRYPT_COST", 12);
        int maxFails = parseIntEnv(env, "LOGIN_MAX_FAILS", 5);
        int lockMinutes = parseIntEnv(env, "LOGIN_LOCK_MINUTES", 15);
        boolean openapiEnabled = Boolean.parseBoolean(env.getProperty("OPENAPI_ENABLED", prod ? "false" : "true"));

        String adminUser = env.getProperty("ADMIN_BOOTSTRAP_USERNAME");
        String adminPassword = env.getProperty("ADMIN_BOOTSTRAP_PASSWORD");

        if (prod) {
            requireNonBlank(dbUrl, "DB_URL");
            requireNonBlank(dbUser, "DB_USER");
            requireNonBlank(dbPassword, "DB_PASSWORD");
            if (!cookieSecure) {
                throw new IllegalStateException("COOKIE_SECURE must be true when SPRING_PROFILES_ACTIVE=prod.");
            }
        } else if (dbPassword == null) {
            // Allow explicit empty password in local dev only.
            dbPassword = "";
        }

        return new AppSettings(
                prod,
                dbUrl,
                dbUser,
                dbPassword,
                poolMax,
                poolMin,
                cookieSecure,
                trustProxy,
                allowedOrigins,
                bcryptCost,
                maxFails,
                lockMinutes,
                openapiEnabled,
                adminUser,
                adminPassword
        );
    }

    @Bean(destroyMethod = "close")
    public DataSource dataSource(AppSettings settings) {
        HikariConfig config = new HikariConfig();
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        config.setJdbcUrl(settings.dbUrl());
        config.setUsername(settings.dbUser());
        config.setPassword(settings.dbPassword());

        config.setMaximumPoolSize(settings.dbPoolMaxSize());
        config.setMinimumIdle(settings.dbPoolMinIdle());
        config.setConnectionTimeout(10_000L);
        config.setMaxLifetime(1_800_000L);
        config.setPoolName("sms-hikari-pool");

        // Leak detection enabled in dev only to flag unclosed connections early.
        if (!settings.prodProfile()) {
            config.setLeakDetectionThreshold(10_000L);
        }

        // MySQL UTF-8 + prepared statement cache tuning.
        config.addDataSourceProperty("useUnicode", "true");
        config.addDataSourceProperty("characterEncoding", "UTF-8");
        config.addDataSourceProperty("serverTimezone", "UTC");
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        return new HikariDataSource(config);
    }

    @Bean
    public Flyway flyway(DataSource dataSource, AppSettings settings) {
        return FlywayConfig.migrate(dataSource, settings.prodProfile());
    }

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        return mapper;
    }

    @Bean
    public JsonResponses jsonResponses(ObjectMapper objectMapper) {
        return new JsonResponses(objectMapper);
    }

    @Bean
    public CsrfTokenService csrfTokenService() {
        return new CsrfTokenService();
    }

    @Bean
    public OriginValidator originValidator(AppSettings settings) {
        return new OriginValidator(settings.allowedOrigins());
    }

    @Bean
    public ClientIpResolver clientIpResolver(AppSettings settings) {
        return new ClientIpResolver(settings.trustProxy());
    }

    @Bean
    public StudentDao studentDao(DataSource dataSource) {
        return new StudentDaoImpl(dataSource);
    }

    @Bean
    public AdminDao adminDao(DataSource dataSource) {
        return new AdminDaoImpl(dataSource);
    }

    @Bean
    public AuditDao auditDao(DataSource dataSource) {
        return new AuditDaoImpl(dataSource);
    }

    @Bean
    public AttendanceDao attendanceDao(DataSource dataSource) {
        return new AttendanceDaoImpl(dataSource);
    }

    @Bean
    public AttendanceService attendanceService(AttendanceDao attendanceDao,
                                               TransactionRunner txRunner,
                                               AuditService auditService) {
        return new AttendanceService(attendanceDao, txRunner, auditService);
    }

    @Bean
    public TransactionRunner transactionRunner(DataSource dataSource) {
        return new TransactionRunner(dataSource);
    }

    @Bean
    public PasswordUtil passwordUtil(AppSettings settings) {
        return new PasswordUtil(settings.bcryptCost());
    }

    @Bean(destroyMethod = "close")
    public LoginRateLimiter loginRateLimiter(AppSettings settings, Clock clock) {
        return new LoginRateLimiter(settings.loginMaxFails(), settings.loginLockMinutes(), clock);
    }

    @Bean(destroyMethod = "close")
    public RegistrationRateLimiter registrationRateLimiter(Clock clock) {
        return new RegistrationRateLimiter(10, Duration.ofHours(1), clock);
    }

    @Bean
    public StudentValidator studentValidator() {
        return new StudentValidator();
    }

    @Bean
    public AuditService auditService(AuditDao auditDao) {
        return new AuditService(auditDao);
    }

    @Bean
    public StudentService studentService(StudentDao studentDao, TransactionRunner txRunner,
                                         AuditService auditService, PasswordUtil passwordUtil,
                                         StudentValidator studentValidator) {
        return new StudentService(studentDao, txRunner, auditService, passwordUtil, studentValidator);
    }

    @Bean
    public StatsService statsService(StudentDao studentDao) {
        return new StatsService(studentDao);
    }

    @Bean
    public AuthService authService(AdminDao adminDao, StudentDao studentDao,
                                   PasswordUtil passwordUtil, LoginRateLimiter rateLimiter) {
        return new AuthService(adminDao, studentDao, passwordUtil, rateLimiter);
    }

    @Bean(initMethod = "initialize")
    public AdminBootstrap adminBootstrap(AdminDao adminDao, PasswordUtil passwordUtil,
                                         AppSettings settings, Flyway flyway) {
        // Depends on Flyway parameter so migrations always finish before bootstrap checks admins table.
        return new AdminBootstrap(
                adminDao,
                passwordUtil,
                settings.adminBootstrapUsername(),
                settings.adminBootstrapPassword(),
                settings.prodProfile()
        );
    }

    private void requireNonBlank(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable in prod: " + name);
        }
    }

    private int parseIntEnv(Environment env, String key, int defaultValue) {
        String raw = env.getProperty(key);
        if (raw == null || raw.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Invalid integer for environment variable " + key + ": " + raw);
        }
    }
}
