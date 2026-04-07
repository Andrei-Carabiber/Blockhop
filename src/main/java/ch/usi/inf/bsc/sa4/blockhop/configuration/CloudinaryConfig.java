package ch.usi.inf.bsc.sa4.blockhop.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

import com.cloudinary.Cloudinary;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class CloudinaryConfig {
    @SuppressWarnings("NullAway")
    @Value("${cloudinary.cloud-name}")
    private String cloudName;

    @SuppressWarnings("NullAway")
    @Value("${cloudinary.api-key}")
    private String apiKey;

    @SuppressWarnings("NullAway")
    @Value("${cloudinary.api-secret}")
    private String apiSecret;

    @Bean
    public Cloudinary cloudinary() {

        Map<String, Object> config = Map.of(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        );

        return new Cloudinary(config);
    }
}
