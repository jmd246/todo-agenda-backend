package com.josh.todoagenda;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

// @SpringBootApplication is the main entry point annotation.
// It enables component scanning, auto-configuration, and Spring Boot setup.
@SpringBootApplication
// @EnableScheduling allows @Scheduled methods (useful for reminder checks).
@EnableScheduling
public class TodoAgendaApplication {

    public static void main(String[] args) {
        // Starts the Spring context and embedded web server.
        SpringApplication.run(TodoAgendaApplication.class, args);
    }
}
