<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Technologies Used - CampusSMS" />
<c:set var="activeNav" value="technologies" />
<%@ include file="../common/header.jspf" %>

<div class="page-header">
    <div>
        <h1 class="page-title">Technologies Used</h1>
        <p class="page-subtitle">Full stack, exact versions from <code>pom.xml</code>, and where each technology is used in CampusSMS.</p>
    </div>
    <div class="actions">
        <a class="btn" href="${ctx}/admin/dashboard">&larr; Back to Dashboard</a>
    </div>
</div>

<section class="card" style="margin-bottom: 1.25rem;" aria-label="Core Stack Summary">
    <h2 class="section-title">Stack Overview</h2>
    <p class="muted" style="margin-bottom: 0.75rem;">
        Built as a layered Java web application (Browser &rarr; AuthFilter &rarr; Servlet / DispatcherServlet &rarr; Controller &rarr; Service &rarr; Plain JDBC DAO &rarr; MySQL 8) packaged as a WAR without ORM frameworks.
    </p>
    <div style="display: flex; flex-wrap: wrap; gap: 0.5rem;">
        <span class="badge badge-course">Java 17</span>
        <span class="badge badge-course">Spring Framework 6.2.19</span>
        <span class="badge badge-course">Jakarta Servlet 6.0</span>
        <span class="badge badge-course">JSP + JSTL 3.0</span>
        <span class="badge badge-course">Plain JDBC + HikariCP 7.1.0</span>
        <span class="badge badge-course">MySQL 8</span>
        <span class="badge badge-course">jBCrypt 0.4</span>
        <span class="badge badge-course">Tomcat 10.1</span>
    </div>
</section>

<section class="card" style="margin-bottom: 1.25rem;" aria-label="Language, Build, and Runtime">
    <h2 class="section-title">Language, Build &amp; Server</h2>
    <div class="table-wrap table-responsive">
        <table>
            <thead>
                <tr>
                    <th>Technology</th>
                    <th>Version</th>
                    <th>Role</th>
                    <th>Where Used</th>
                </tr>
            </thead>
            <tbody>
                <tr>
                    <td data-label="Technology"><strong>Java (JDK)</strong></td>
                    <td data-label="Version"><code>17</code></td>
                    <td data-label="Role">Primary backend language (<code>maven.compiler.release</code>)</td>
                    <td data-label="Where Used"><code>src/main/java/com/sms/</code></td>
                </tr>
                <tr>
                    <td data-label="Technology"><strong>Apache Maven</strong></td>
                    <td data-label="Version"><code>WAR build</code></td>
                    <td data-label="Role">Dependency management &amp; packaging (Compiler <code>3.16.0</code>, WAR <code>3.5.1</code>, Surefire <code>3.7.0</code>)</td>
                    <td data-label="Where Used"><code>pom.xml</code>, <code>target/student-management-system.war</code></td>
                </tr>
                <tr>
                    <td data-label="Technology"><strong>Apache Tomcat</strong></td>
                    <td data-label="Version"><code>10.1</code></td>
                    <td data-label="Role">Jakarta EE 10 servlet container hosting the WAR</td>
                    <td data-label="Where Used"><code>WEB-INF/web.xml</code>, runtime deployment</td>
                </tr>
            </tbody>
        </table>
    </div>
</section>

<section class="card" style="margin-bottom: 1.25rem;" aria-label="Backend and Web Frameworks">
    <h2 class="section-title">Backend &amp; Web Layer</h2>
    <div class="table-wrap table-responsive">
        <table>
            <thead>
                <tr>
                    <th>Technology</th>
                    <th>Version</th>
                    <th>Role</th>
                    <th>Where Used</th>
                </tr>
            </thead>
            <tbody>
                <tr>
                    <td data-label="Technology"><strong>Spring Core &amp; Context</strong></td>
                    <td data-label="Version"><code>6.2.19</code></td>
                    <td data-label="Role">IoC container &amp; constructor dependency injection (no <code>spring-jdbc</code>)</td>
                    <td data-label="Where Used"><code>config/AppConfig.java</code>, <code>service/*</code></td>
                </tr>
                <tr>
                    <td data-label="Technology"><strong>Spring Web MVC</strong></td>
                    <td data-label="Version"><code>6.2.19</code></td>
                    <td data-label="Role"><code>DispatcherServlet</code>, controllers, view resolution, CSRF interceptor, exception advice</td>
                    <td data-label="Where Used"><code>config/WebConfig.java</code>, <code>config/WebAppInitializer.java</code>, <code>config/CsrfInterceptor.java</code>, <code>controller/*</code></td>
                </tr>
                <tr>
                    <td data-label="Technology"><strong>Jakarta Servlet API</strong></td>
                    <td data-label="Version"><code>6.0.0</code></td>
                    <td data-label="Role">Login/logout servlets, auth filter, <code>HttpSession</code> (15 min), HttpOnly cookies</td>
                    <td data-label="Where Used"><code>servlet/LoginServlet.java</code>, <code>servlet/LogoutServlet.java</code>, <code>filter/AuthFilter.java</code>, <code>util/SessionKeys.java</code></td>
                </tr>
                <tr>
                    <td data-label="Technology"><strong>JSP + JSTL</strong></td>
                    <td data-label="Version"><code>3.0.0 / 3.0.1</code></td>
                    <td data-label="Role">Server-rendered views with <code>&lt;c:out&gt;</code> XSS escaping and Spring form tags (GlassFish JSTL impl)</td>
                    <td data-label="Where Used"><code>WEB-INF/views/**/*.jsp</code>, <code>WEB-INF/views/common/*.jspf</code></td>
                </tr>
            </tbody>
        </table>
    </div>
</section>

<section class="card" style="margin-bottom: 1.25rem;" aria-label="Database and Persistence">
    <h2 class="section-title">Database &amp; Persistence</h2>
    <div class="table-wrap table-responsive">
        <table>
            <thead>
                <tr>
                    <th>Technology</th>
                    <th>Version</th>
                    <th>Role</th>
                    <th>Where Used</th>
                </tr>
            </thead>
            <tbody>
                <tr>
                    <td data-label="Technology"><strong>MySQL</strong></td>
                    <td data-label="Version"><code>8.x</code></td>
                    <td data-label="Role">Relational database storing <code>admins</code>, <code>students</code>, and <code>attendance</code> tables</td>
                    <td data-label="Where Used"><code>sql/schema.sql</code>, <code>sql/sample_data.sql</code></td>
                </tr>
                <tr>
                    <td data-label="Technology"><strong>Plain JDBC (MySQL Connector/J)</strong></td>
                    <td data-label="Version"><code>9.2.0</code></td>
                    <td data-label="Role">Direct <code>PreparedStatement</code> queries with try-with-resources (no JPA / Hibernate ORM / <code>JdbcTemplate</code>)</td>
                    <td data-label="Where Used"><code>dao/StudentDaoImpl.java</code>, <code>dao/AdminDaoImpl.java</code>, <code>dao/AttendanceDaoImpl.java</code></td>
                </tr>
                <tr>
                    <td data-label="Technology"><strong>HikariCP</strong></td>
                    <td data-label="Version"><code>7.1.0</code></td>
                    <td data-label="Role">High-performance JDBC connection pool configured from <code>db.properties</code></td>
                    <td data-label="Where Used"><code>config/AppConfig.java</code>, <code>src/main/resources/db.properties</code></td>
                </tr>
            </tbody>
        </table>
    </div>
</section>

<section class="card" style="margin-bottom: 1.25rem;" aria-label="Validation, Security, and Logging">
    <h2 class="section-title">Validation, Security &amp; Logging</h2>
    <div class="table-wrap table-responsive">
        <table>
            <thead>
                <tr>
                    <th>Technology</th>
                    <th>Version</th>
                    <th>Role</th>
                    <th>Where Used</th>
                </tr>
            </thead>
            <tbody>
                <tr>
                    <td data-label="Technology"><strong>Jakarta Bean Validation</strong></td>
                    <td data-label="Version"><code>3.0.2</code></td>
                    <td data-label="Role">Declarative server-side validation annotations (<code>@Valid</code>, <code>@NotBlank</code>, <code>@Pattern</code>, etc.)</td>
                    <td data-label="Where Used"><code>model/Student.java</code>, <code>model/ContactForm.java</code>, <code>controller/*</code></td>
                </tr>
                <tr>
                    <td data-label="Technology"><strong>Hibernate Validator</strong></td>
                    <td data-label="Version"><code>8.0.6.Final</code></td>
                    <td data-label="Role">Reference implementation for Bean Validation only (not Hibernate ORM)</td>
                    <td data-label="Where Used"><code>pom.xml</code> (runtime validation engine)</td>
                </tr>
                <tr>
                    <td data-label="Technology"><strong>jBCrypt</strong></td>
                    <td data-label="Version"><code>0.4</code></td>
                    <td data-label="Role">Adaptive BCrypt password hashing and verification</td>
                    <td data-label="Where Used"><code>util/PasswordUtil.java</code>, <code>service/AuthService.java</code>, <code>service/StudentService.java</code></td>
                </tr>
                <tr>
                    <td data-label="Technology"><strong>CSRF Protection</strong></td>
                    <td data-label="Version"><code>Custom</code></td>
                    <td data-label="Role">Per-session token checked on POST forms and in Spring MVC / <code>LoginServlet</code></td>
                    <td data-label="Where Used"><code>util/CsrfUtil.java</code>, <code>config/CsrfInterceptor.java</code>, <code>WEB-INF/views/common/csrf.jspf</code></td>
                </tr>
                <tr>
                    <td data-label="Technology"><strong>SLF4J Simple</strong></td>
                    <td data-label="Version"><code>2.0.17</code></td>
                    <td data-label="Role">Logging facade and binding for HikariCP and validator output</td>
                    <td data-label="Where Used"><code>pom.xml</code></td>
                </tr>
            </tbody>
        </table>
    </div>
</section>

<section class="card" aria-label="Frontend and Testing">
    <h2 class="section-title">Frontend &amp; Testing</h2>
    <div class="table-wrap table-responsive">
        <table>
            <thead>
                <tr>
                    <th>Technology</th>
                    <th>Version</th>
                    <th>Role</th>
                    <th>Where Used</th>
                </tr>
            </thead>
            <tbody>
                <tr>
                    <td data-label="Technology"><strong>HTML5 + Custom CSS3</strong></td>
                    <td data-label="Version"><code>Plain CSS</code></td>
                    <td data-label="Role">Responsive dark/light theme system via CSS custom properties, no CSS frameworks</td>
                    <td data-label="Where Used"><code>src/main/webapp/css/style.css</code></td>
                </tr>
                <tr>
                    <td data-label="Technology"><strong>Vanilla JavaScript</strong></td>
                    <td data-label="Version"><code>ES6+</code></td>
                    <td data-label="Role">Theme persistence, sidebar drawer, password toggle, delete modal, toast auto-dismiss</td>
                    <td data-label="Where Used"><code>src/main/webapp/js/app.js</code></td>
                </tr>
                <tr>
                    <td data-label="Technology"><strong>JUnit Jupiter (JUnit 5)</strong></td>
                    <td data-label="Version"><code>5.14.5</code></td>
                    <td data-label="Role">Unit tests for hashing, services, auth behavior, and bean validation (test scope)</td>
                    <td data-label="Where Used"><code>src/test/java/com/sms/</code></td>
                </tr>
                <tr>
                    <td data-label="Technology"><strong>GlassFish Expressly (Jakarta EL)</strong></td>
                    <td data-label="Version"><code>5.0.0</code></td>
                    <td data-label="Role">EL implementation required to run Bean Validation tests outside Tomcat (test scope)</td>
                    <td data-label="Where Used"><code>pom.xml</code> (test scope)</td>
                </tr>
            </tbody>
        </table>
    </div>
</section>

<%@ include file="../common/footer.jspf" %>
