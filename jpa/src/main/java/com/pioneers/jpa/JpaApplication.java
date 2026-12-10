package com.pioneers.jpa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the JPA application.
 *
 * @author abdelaziz
 */
@SpringBootApplication
public class JpaApplication {

    /**
     * Starts the Spring Boot application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(JpaApplication.class, args);
    }

}
