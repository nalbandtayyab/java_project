package com.sms.servlet;

import com.sms.util.JsonResponses;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import javax.sql.DataSource;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

/**
 * Exact-match health endpoint (/api/v1/health).
 * Exempt from auth, CSRF, and rate limiting. Reveals UP/DOWN status only.
 */
@WebServlet(name = "healthServlet", urlPatterns = "/api/v1/health")
public class HealthServlet extends HttpServlet {

    private DataSource dataSource;
    private JsonResponses jsonResponses;

    @Override
    public void init() throws ServletException {
        WebApplicationContext ctx =
                WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext());
        this.dataSource = ctx.getBean(DataSource.class);
        this.jsonResponses = ctx.getBean(JsonResponses.class);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        boolean healthy = checkDatabase();
        if (healthy) {
            jsonResponses.writeJson(resp, HttpServletResponse.SC_OK, Map.of("status", "UP"));
        } else {
            jsonResponses.writeJson(resp, HttpServletResponse.SC_SERVICE_UNAVAILABLE, Map.of("status", "DOWN"));
        }
    }

    private boolean checkDatabase() {
        try (Connection conn = dataSource.getConnection()) {
            return conn.isValid(1);
        } catch (SQLException e) {
            return false;
        }
    }
}
