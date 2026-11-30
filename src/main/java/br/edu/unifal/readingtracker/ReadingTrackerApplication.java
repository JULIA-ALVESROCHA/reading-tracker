package br.edu.unifal.readingtracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Entry point. Starts the REST API and serves the frontend from src/main/resources/static. */
@SpringBootApplication
public class ReadingTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReadingTrackerApplication.class, args);
    }
}
