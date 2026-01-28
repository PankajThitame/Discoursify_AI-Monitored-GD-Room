package org.cdac;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * WHY:
 * This is the main entry point of the Spring Boot application.
 * It starts the embedded server and loads all application components.
 *
 * LINKED WHERE:
 * - Scans: org.cdac package for controllers, services, configs, and repositories
 * - Bootstraps: Spring context and dependency injection
 *
 * WHAT IF:
 * - If missing or misconfigured:
 *   The application will not start or components won’t be detected.
 *
 * REAL WORLD MAPPING:
 * This is like turning on the main power switch of a building
 * that activates all departments inside.
 */
@SpringBootApplication(scanBasePackages = "org.cdac")
public class DiscoursifyApplication {

    /**
     * WHY:
     * Launches the Spring Boot application.
     *
     * LINKED WHERE:
     * - Called by JVM when application starts
     *
     * REAL WORLD MAPPING:
     * This is like pressing the "Start" button
     * to open the building for operation.
     */
    public static void main(String[] args) {
        SpringApplication.run(DiscoursifyApplication.class, args);
    }
}
