package ch.usi.inf.bsc.sa4.blockhop.controller;

import org.springframework.boot.webmvc.test.autoconfigure.MockMvcBuilderCustomizer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/// Configuration class providing default MockMvc settings for authenticated tests.
/// This ensures CSRF tokens are included by default in test requests.
@TestConfiguration(proxyBeanMethods = false)
public class MockMvcDefaultsTestConfiguration {
    /// Explicit default constructor to satisfy PMD codestyle requirements.
    @SuppressWarnings("PMD.UnnecessaryConstructor")
    public MockMvcDefaultsTestConfiguration() {
        // This constructor is intentionally empty. Nothing special is needed here.
    }

    /// Configures MockMvc to apply CSRF to all requests by default.
    @Bean
    MockMvcBuilderCustomizer csrfByDefault() {
        return builder -> builder.defaultRequest(get("/").with(csrf()));
    }
}