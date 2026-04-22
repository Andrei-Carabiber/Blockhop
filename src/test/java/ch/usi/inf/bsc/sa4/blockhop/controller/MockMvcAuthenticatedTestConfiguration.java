package ch.usi.inf.bsc.sa4.blockhop.controller;

import org.springframework.boot.webmvc.test.autoconfigure.MockMvcBuilderCustomizer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;


/// Provides default security configurations for MockMvc tests.
///
/// This configuration ensures that CSRF and OAuth2 login attributes are
/// applied to MockMvc requests by default.
///
@TestConfiguration(proxyBeanMethods = false)
public class MockMvcAuthenticatedTestConfiguration {

    /// Default constructor to satisfy static analysis requirements.
    @SuppressWarnings("PMD.UnnecessaryConstructor")
    public MockMvcAuthenticatedTestConfiguration() {
        // This constructor is intentionally empty. Nothing special is needed here.

    }

    /// Customizes MockMvc to include CSRF and OAuth2 attributes by default.
    ///
    /// @return a MockMvcBuilderCustomizer that applies default security settings
    ///
    @Bean
    public MockMvcBuilderCustomizer csrfByDefault() {
        return builder -> builder.defaultRequest(get("/")
                .with(csrf())
                .with(oauth2Login().attributes(attributes -> attributes.put("sub", "User1"))));
    }
}