package ch.usi.inf.bsc.sa4.blockhop.controller;

import java.util.Map;

import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/// Factory for RestTestClient instances with a servlet-side mocked OAuth2 principal.
final class AuthenticatedRestTestClientFactory {

    /// The OAuth2 subject attribute key.
    private static final String SUB = "sub";

    /// The OAuth2 email attribute key.
    private static final String EMAIL = "email";

    /// The MVC application context used to build MockMvc-backed clients.
    private final WebApplicationContext webApplicationContext;

    AuthenticatedRestTestClientFactory(final WebApplicationContext webApplicationContext) {
        this.webApplicationContext = webApplicationContext;
    }

    /// Creates a RestTestClient authenticated as the given user id.
    ///
    /// @param userId the value exposed as the OAuth2 `sub` claim
    /// @return an authenticated RestTestClient
    RestTestClient authenticatedClient(final String userId) {
        return authenticatedClient(userId, Map.of());
    }

    /// Creates a RestTestClient authenticated as the given user id and email.
    ///
    /// @param userId the value exposed as the OAuth2 `sub` claim
    /// @param email the value exposed as the OAuth2 `email` claim
    /// @return an authenticated RestTestClient
    RestTestClient authenticatedClient(final String userId, final String email) {
        return authenticatedClient(userId, Map.of(EMAIL, email));
    }

    private RestTestClient authenticatedClient(final String userId, final Map<String, Object> extraAttributes) {
        return RestTestClient.bindToApplicationContext(webApplicationContext)
                .configureServer(builder -> builder
                        .apply(springSecurity())
                        .defaultRequest(get("/")
                                .with(csrf())
                                .with(oauth2Login().attributes(attributes -> {
                                    attributes.put(SUB, userId);
                                    attributes.putAll(extraAttributes);
                                }))))
                .build();
    }
}
