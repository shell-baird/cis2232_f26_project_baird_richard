package ca.hccis.osrsapplication;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the OSRS Gold Management application.
 *
 * Responsible for starting the Spring Boot application
 * and initializing the embedded web server.
 * Application URL: http://localhost:8080/
 *
 * @author RB
 * @date 17/12/2026
 */
@SpringBootApplication(scanBasePackages = "ca.hccis")
public class OsrsApplication {

    /**
     * Main method used to launch the OSRS Gold Management
     * application.
     *
     * Initializes the Spring application context and starts
     * the embedded web server, allowing users to access
     * the website and its API endpoints.
     *
     * @param args optional command-line arguments supplied
     *             when starting the application
     */
    public static void main(String[] args) {

        // Display a message indicating application startup.
        System.out.println(">>> STARTING MY OSRS APPLICATION <<<");

        // Initialize and start the Spring Boot application.
        SpringApplication.run(OsrsApplication.class, args);
    }
}