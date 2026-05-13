package ch.usi.inf.bsc.sa4.blockhop.controller;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.context.WebApplicationContext;

/// Configuration class providing default RestTestClient settings for tests.
/// This ensures CSRF tokens are included by default in test requests.
@TestConfiguration(proxyBeanMethods = false)
@SuppressWarnings("PMD.AtLeastOneConstructor")
public class RestTestClientDefaultsTestConfiguration {

    /// Configures MockMvc to apply CSRF to all requests by default.
    ///
    /// @return a MockMvcBuilderCustomizer that pre-populates the CSRF post-processor
    @Bean
    /* default */ MockMvcBuilderCustomizer csrfByDefault() {
        return builder -> builder.defaultRequest(MockMvcRequestBuilders.get("/")
                .with(SecurityMockMvcRequestPostProcessors.csrf()));
    }

    /// Exposes a RestTestClient wired to the auto-configured MockMvc.
    ///
    /// @param mockMvc the MockMvc instance provided by the test application context
    /// @return a RestTestClient ready for use in controller tests
    @Bean
    /* default */ RestTestClient restTestClient(final MockMvc mockMvc) {
        return RestTestClient.bindTo(mockMvc).build();
    }

    /// Exposes a factory for RestTestClient instances with a specific OAuth2 principal.
    ///
    /// @param webApplicationContext the MVC application context used by the test
    /// @return a factory for authenticated RestTestClient instances
    @Bean
    /* default */ AuthenticatedRestTestClientFactory authenticatedRestTestClientFactory(
            final WebApplicationContext webApplicationContext) {
        return new AuthenticatedRestTestClientFactory(webApplicationContext);
    }
}
