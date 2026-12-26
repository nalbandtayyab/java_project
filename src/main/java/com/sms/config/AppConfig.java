package com.sms.config;

import com.sms.dao.AdminDao;
import com.sms.dao.AdminDaoImpl;
import com.sms.dao.AttendanceDao;
import com.sms.dao.AttendanceDaoImpl;
import com.sms.dao.StudentDao;
import com.sms.dao.StudentDaoImpl;
import com.sms.service.AttendanceService;
import com.sms.service.AuthService;
import com.sms.service.StudentService;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;

import javax.sql.DataSource;

/**
 * Spring root application context configuration.
 * Declares DataSource, DAOs, and Services explicitly using constructor injection.
 */
@Configuration
@PropertySource("classpath:db.properties")
public class AppConfig {

    @Bean(destroyMethod = "close")
    public DataSource dataSource(Environment env) {
        HikariConfig config = new HikariConfig();
        config.setDriverClassName(env.getRequiredProperty("db.driver"));
        config.setJdbcUrl(env.getRequiredProperty("db.url"));
        config.setUsername(env.getRequiredProperty("db.username"));
        config.setPassword(env.getRequiredProperty("db.password"));

        config.setMaximumPoolSize(env.getProperty("db.pool.maxSize", Integer.class, 10));
        config.setMinimumIdle(env.getProperty("db.pool.minIdle", Integer.class, 2));
        config.setConnectionTimeout(env.getProperty("db.pool.connectionTimeoutMs", Long.class, 10000L));
        config.setPoolName("sms-hikari-pool");

        return new HikariDataSource(config);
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
    public AttendanceDao attendanceDao(DataSource dataSource) {
        return new AttendanceDaoImpl(dataSource);
    }

    @Bean
    public AttendanceService attendanceService(AttendanceDao attendanceDao) {
        return new AttendanceService(attendanceDao);
    }

    @Bean
    public StudentService studentService(StudentDao studentDao) {
        return new StudentService(studentDao);
    }

    @Bean
    public AuthService authService(AdminDao adminDao, StudentDao studentDao) {
        return new AuthService(adminDao, studentDao);
    }
}
