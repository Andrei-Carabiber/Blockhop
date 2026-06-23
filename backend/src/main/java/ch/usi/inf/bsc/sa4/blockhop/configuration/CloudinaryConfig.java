/*
 * Copyright (C) 2026 AbsoluteNanoKernels
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */


/*
 * Copyright (C) 2026 AbsoluteNanoKernels
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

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
     * @param apiKey    Cloudinary API key
     * @param apiSecret Cloudinary API secret
     */
    public CloudinaryConfig(
            @Value("${cloudinary.cloud-name}") final String cloudName,
            @Value("${cloudinary.api-key}") final String apiKey,
            @Value("${cloudinary.api-secret}") final String apiSecret) {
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
                "secure", Boolean.TRUE);

        return new Cloudinary(config);
    }
}