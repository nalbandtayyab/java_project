package com.sms.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.security.CsrfInterceptor;
import com.sms.security.CsrfTokenService;
import com.sms.security.OriginValidator;
import com.sms.util.JsonResponses;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;
import java.util.Objects;

/**
 * Spring MVC REST child context. JSON only — shares ObjectMapper and security helpers
 * from the parent root context (AppConfig) via constructor injection.
 */
@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "com.sms.web")
public class WebConfig implements WebMvcConfigurer {

    private final ObjectMapper objectMapper;
    private final CsrfTokenService csrfTokenService;
    private final OriginValidator originValidator;
    private final JsonResponses jsonResponses;

    public WebConfig(ObjectMapper objectMapper,
                     CsrfTokenService csrfTokenService,
                     OriginValidator originValidator,
                     JsonResponses jsonResponses) {
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper must not be null");
        this.csrfTokenService = Objects.requireNonNull(csrfTokenService, "csrfTokenService must not be null");
        this.originValidator = Objects.requireNonNull(originValidator, "originValidator must not be null");
        this.jsonResponses = Objects.requireNonNull(jsonResponses, "jsonResponses must not be null");
    }

    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        converters.add(new MappingJackson2HttpMessageConverter(objectMapper));
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // DispatcherServlet is mapped to /api/v1/*, so CsrfInterceptor covers every non-GET REST route.
        // GET /api/v1/csrf and other safe methods are skipped inside CsrfInterceptor.
        registry.addInterceptor(new CsrfInterceptor(csrfTokenService, originValidator, jsonResponses));
    }
}
