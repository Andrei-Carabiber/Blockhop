package ch.usi.inf.bsc.sa4.blockhop.configuration;

import com.cloudinary.Cloudinary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * Configuration class for Cloudinary integration.
 */
@Configuration
public class CloudinaryConfig {

    /**
     * Cloudinary cloud name.
     */
    private final String cloudName;

    /**
     * Cloudinary API key.
     */
    private final String apiKey;

    /**
     * Cloudinary API secret.
     */
    private final String apiSecret;

    /**
     * Constructs Cloudinary configuration with required credentials.
     *
     * @param cloudName Cloudinary cloud name
     * @param apiKey Cloudinary API key
     * @param apiSecret Cloudinary API secret
     */
    public CloudinaryConfig(
            @Value("${cloudinary.cloud-name}") final String cloudName,
            @Value("${cloudinary.api-key}") final String apiKey,
            @Value("${cloudinary.api-secret}") final String apiSecret
    ) {
        this.cloudName = cloudName;
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
    }

    /**
     * Creates Cloudinary bean.
     *
     * @return configured Cloudinary instance
     */
    @Bean
    public Cloudinary cloudinary() {
        final Map<String, Object> config = Map.of(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", Boolean.TRUE
        );

        return new Cloudinary(config);
    }
}