package com.sms.config;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

/**
 * Registers the Spring root context (AppConfig) and DispatcherServlet (WebConfig)
 * programmatically with Tomcat 10.1.
 *
 * Exact-match @WebServlet mappings (/login, /logout) automatically take precedence
 * over DispatcherServlet's default "/" mapping in the Jakarta Servlet specification.
 */
public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[] { AppConfig.class };
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[] { WebConfig.class };
    }

    @Override
    protected String[] getServletMappings() {
        return new String[] { "/" };
    }

    @Override
    public void onStartup(ServletContext servletContext) throws ServletException {
        super.onStartup(servletContext);
        // 15-minute session timeout and HttpOnly session cookies for all requests.
        servletContext.setSessionTimeout(15);
        servletContext.getSessionCookieConfig().setHttpOnly(true);
    }
}
