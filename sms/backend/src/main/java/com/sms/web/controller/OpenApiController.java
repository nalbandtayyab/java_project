package com.sms.web.controller;

import com.sms.config.AppSettings;
import com.sms.exception.NotFoundException;
import com.sms.security.SessionKeys;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Objects;

/**
 * Serves the OpenAPI 3 JSON specification at GET /api/v1/openapi.json when OPENAPI_ENABLED=true.
 * Uses pure swagger-core-jakarta without Spring Boot or Swagger UI (CSP is default-src 'none').
 */
@RestController
public class OpenApiController {

    private final AppSettings appSettings;

    public OpenApiController(AppSettings appSettings) {
        this.appSettings = Objects.requireNonNull(appSettings, "appSettings must not be null");
    }

    @GetMapping(value = "/openapi.json", produces = "application/json")
    public ResponseEntity<String> spec() {
        if (!appSettings.openapiEnabled()) {
            throw new NotFoundException("OpenAPI specification is disabled.");
        }
        return ResponseEntity.ok(Json.pretty(buildSpec()));
    }

    private OpenAPI buildSpec() {
        Components components = new Components()
                .addSecuritySchemes("sessionCookie", new SecurityScheme()
                        .type(SecurityScheme.Type.APIKEY)
                        .in(SecurityScheme.In.COOKIE)
                        .name(SessionKeys.SESSION_COOKIE_NAME))
                .addSecuritySchemes("csrfHeader", new SecurityScheme()
                        .type(SecurityScheme.Type.APIKEY)
                        .in(SecurityScheme.In.HEADER)
                        .name(SessionKeys.CSRF_HEADER_NAME));

        SecurityRequirement authAndCsrf = new SecurityRequirement()
                .addList("sessionCookie")
                .addList("csrfHeader");

        Paths paths = new Paths()
                // Servlet endpoints documented manually
                .addPathItem("/api/v1/auth/login", new PathItem().post(new Operation()
                        .tags(List.of("Auth (Servlet)"))
                        .summary("Authenticate admin or student; rotates session ID and CSRF token")
                        .addSecurityItem(new SecurityRequirement().addList("csrfHeader"))
                        .requestBody(new RequestBody().required(true).content(new Content().addMediaType(
                                "application/json",
                                new MediaType().schema(new Schema<>()
                                        .addProperty("role", new StringSchema()._enum(List.of("admin", "student")))
                                        .addProperty("username", new StringSchema())
                                        .addProperty("password", new StringSchema().format("password"))
                                        .addProperty("remember", new Schema<>().type("boolean"))))))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse().description("Authenticated; returns role, username, csrfToken"))
                                .addApiResponse("401", new ApiResponse().description("Invalid credentials"))
                                .addApiResponse("403", new ApiResponse().description("Invalid origin or CSRF token"))
                                .addApiResponse("429", new ApiResponse().description("Too many failed attempts")))))
                .addPathItem("/api/v1/auth/logout", new PathItem().post(new Operation()
                        .tags(List.of("Auth (Servlet)"))
                        .summary("Invalidate session and clear SMSSESSION cookie")
                        .addSecurityItem(authAndCsrf)
                        .responses(new ApiResponses()
                                .addApiResponse("204", new ApiResponse().description("Logged out"))
                                .addApiResponse("403", new ApiResponse().description("Invalid origin or CSRF token")))))
                .addPathItem("/api/v1/health", new PathItem().get(new Operation()
                        .tags(List.of("Health (Servlet)"))
                        .summary("Database liveness check")
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse().description("UP"))
                                .addApiResponse("503", new ApiResponse().description("DOWN")))))
                // Spring MVC REST controller endpoints
                .addPathItem("/api/v1/csrf", new PathItem().get(new Operation()
                        .tags(List.of("Auth")).summary("Get session CSRF token and rememberedUsername")
                        .responses(new ApiResponses().addApiResponse("200", new ApiResponse().description("OK")))))
                .addPathItem("/api/v1/auth/me", new PathItem().get(new Operation()
                        .tags(List.of("Auth")).summary("Current session identity")
                        .addSecurityItem(new SecurityRequirement().addList("sessionCookie"))
                        .responses(new ApiResponses()
                                .addApiResponse("200", new ApiResponse().description("OK"))
                                .addApiResponse("401", new ApiResponse().description("Unauthenticated")))))
                .addPathItem("/api/v1/auth/register", new PathItem().post(new Operation()
                        .tags(List.of("Auth")).summary("Register a student account")
                        .addSecurityItem(new SecurityRequirement().addList("csrfHeader"))
                        .responses(new ApiResponses()
                                .addApiResponse("201", new ApiResponse().description("Created"))
                                .addApiResponse("400", new ApiResponse().description("Validation failed"))
                                .addApiResponse("409", new ApiResponse().description("Duplicate username/email"))
                                .addApiResponse("429", new ApiResponse().description("Rate limited")))))
                .addPathItem("/api/v1/admin/stats", new PathItem().get(new Operation()
                        .tags(List.of("Admin Stats")).summary("Dashboard statistics and distinct courses")
                        .addSecurityItem(new SecurityRequirement().addList("sessionCookie"))
                        .responses(new ApiResponses().addApiResponse("200", new ApiResponse().description("OK")))))
                .addPathItem("/api/v1/admin/students", new PathItem()
                        .get(new Operation().tags(List.of("Admin Students"))
                                .summary("Search, filter, sort, and paginate students")
                                .addSecurityItem(new SecurityRequirement().addList("sessionCookie"))
                                .responses(new ApiResponses().addApiResponse("200", new ApiResponse().description("OK"))))
                        .post(new Operation().tags(List.of("Admin Students"))
                                .summary("Create student")
                                .addSecurityItem(authAndCsrf)
                                .responses(new ApiResponses()
                                        .addApiResponse("201", new ApiResponse().description("Created"))
                                        .addApiResponse("409", new ApiResponse().description("Duplicate")))))
                .addPathItem("/api/v1/admin/students/{id}", new PathItem()
                        .get(new Operation().tags(List.of("Admin Students")).summary("Get student by ID")
                                .addSecurityItem(new SecurityRequirement().addList("sessionCookie"))
                                .responses(new ApiResponses()
                                        .addApiResponse("200", new ApiResponse().description("OK"))
                                        .addApiResponse("404", new ApiResponse().description("Not found"))))
                        .put(new Operation().tags(List.of("Admin Students")).summary("Update student by ID")
                                .addSecurityItem(authAndCsrf)
                                .responses(new ApiResponses()
                                        .addApiResponse("200", new ApiResponse().description("OK"))
                                        .addApiResponse("404", new ApiResponse().description("Not found"))
                                        .addApiResponse("409", new ApiResponse().description("Duplicate"))))
                        .delete(new Operation().tags(List.of("Admin Students")).summary("Delete student by ID")
                                .addSecurityItem(authAndCsrf)
                                .responses(new ApiResponses()
                                        .addApiResponse("204", new ApiResponse().description("Deleted"))
                                        .addApiResponse("404", new ApiResponse().description("Not found")))))
                .addPathItem("/api/v1/student/profile", new PathItem()
                        .get(new Operation().tags(List.of("Student Profile")).summary("Get signed-in student profile")
                                .addSecurityItem(new SecurityRequirement().addList("sessionCookie"))
                                .responses(new ApiResponses().addApiResponse("200", new ApiResponse().description("OK"))))
                        .patch(new Operation().tags(List.of("Student Profile")).summary("Update mobile and address only")
                                .addSecurityItem(authAndCsrf)
                                .responses(new ApiResponses()
                                        .addApiResponse("200", new ApiResponse().description("Updated"))
                                        .addApiResponse("400", new ApiResponse().description("Validation failed")))))
                .addPathItem("/api/v1/admin/attendance", new PathItem()
                        .get(new Operation().tags(List.of("Admin Attendance")).summary("Attendance overview and filtered records")
                                .addSecurityItem(new SecurityRequirement().addList("sessionCookie"))
                                .responses(new ApiResponses().addApiResponse("200", new ApiResponse().description("OK"))))
                        .post(new Operation().tags(List.of("Admin Attendance")).summary("Save/update batch attendance for date and subject")
                                .addSecurityItem(authAndCsrf)
                                .responses(new ApiResponses()
                                        .addApiResponse("200", new ApiResponse().description("Saved"))
                                        .addApiResponse("400", new ApiResponse().description("Validation failed")))))
                .addPathItem("/api/v1/admin/attendance/{id}", new PathItem()
                        .delete(new Operation().tags(List.of("Admin Attendance")).summary("Delete an attendance entry")
                                .addSecurityItem(authAndCsrf)
                                .responses(new ApiResponses()
                                        .addApiResponse("204", new ApiResponse().description("Deleted"))
                                        .addApiResponse("404", new ApiResponse().description("Not found")))))
                .addPathItem("/api/v1/student/attendance", new PathItem()
                        .get(new Operation().tags(List.of("Student Attendance")).summary("Signed-in student's subject-wise attendance")
                                .addSecurityItem(new SecurityRequirement().addList("sessionCookie"))
                                .responses(new ApiResponses().addApiResponse("200", new ApiResponse().description("OK")))));

        return new OpenAPI()
                .info(new Info()
                        .title("Student Ledger API")
                        .version("1.0.0")
                        .description("REST API for role-based student record management."))
                .components(components)
                .paths(paths);
    }
}
