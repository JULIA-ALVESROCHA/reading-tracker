package br.edu.unifal.readingtracker.controller;

import br.edu.unifal.readingtracker.seed.SeedService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** POST /api/reset: deletes all data and loads the seed again (FR-07). */
@RestController
@RequestMapping("/api/reset")
public class ResetController {

    private final SeedService seedService;

    public ResetController(SeedService seedService) {
        this.seedService = seedService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reset() {
        seedService.reset();
    }
}
