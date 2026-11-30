package br.edu.unifal.readingtracker.seed;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Runs at startup and loads the seed only when the database is empty (first run). */
@Component
public class SeedRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedRunner.class);

    private final SeedService seedService;

    public SeedRunner(SeedService seedService) {
        this.seedService = seedService;
    }

    @Override
    public void run(String... args) {
        if (seedService.isEmpty()) {
            seedService.loadSeed();
            log.info("Database was empty: seed.json loaded.");
        } else {
            log.info("Database already has data: seed.json not loaded.");
        }
    }
}
