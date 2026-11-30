package br.edu.unifal.readingtracker.controller;

import br.edu.unifal.readingtracker.dto.ReadingDto;
import br.edu.unifal.readingtracker.service.ReadingService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** HTTP layer for readings. New readings are added through /api/books/{id}/readings. */
@RestController
@RequestMapping("/api/readings")
public class ReadingController {

    private final ReadingService readingService;

    public ReadingController(ReadingService readingService) {
        this.readingService = readingService;
    }

    /** All readings, for the reading log. */
    @GetMapping
    public List<ReadingDto> list() {
        return readingService.findAll();
    }

    @GetMapping("/{id}")
    public ReadingDto get(@PathVariable Long id) {
        return readingService.findById(id);
    }

    @PutMapping("/{id}")
    public ReadingDto update(@PathVariable Long id, @RequestBody ReadingDto reading) {
        return readingService.update(id, reading);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        readingService.delete(id);
    }
}
