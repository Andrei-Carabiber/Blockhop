package ch.usi.inf.bsc.sa4.blockhop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Blockhop Spring Boot application.
 */
@SpringBootApplication
public final class BlockhopApplication {

    private BlockhopApplication() {
        // prevent instantiation
    }

    /**
     * Starts the Spring Boot application.
     *
     * @param args application arguments
     */
    public static void main(final String[] args) {
        SpringApplication.run(BlockhopApplication.class, args);
    }
}