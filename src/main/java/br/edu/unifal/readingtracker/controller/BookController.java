package br.edu.unifal.readingtracker.controller;

import br.edu.unifal.readingtracker.dto.BookDto;
import br.edu.unifal.readingtracker.dto.ReadingDto;
import br.edu.unifal.readingtracker.service.BookService;
import br.edu.unifal.readingtracker.service.ReadingService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** HTTP layer for books and for the readings of one book. */
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;
    private final ReadingService readingService;

    public BookController(BookService bookService, ReadingService readingService) {
        this.bookService = bookService;
        this.readingService = readingService;
    }

    @GetMapping
    public List<BookDto> list() {
        return bookService.findAll();
    }

    @GetMapping("/{id}")
    public BookDto get(@PathVariable Long id) {
        return bookService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookDto create(@RequestBody BookDto book) {
        return bookService.create(book);
    }

    @PutMapping("/{id}")
    public BookDto update(@PathVariable Long id, @RequestBody BookDto book) {
        return bookService.update(id, book);
    }

    /** Deleting a book also deletes its readings. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        bookService.delete(id);
    }

    @GetMapping("/{id}/readings")
    public List<ReadingDto> listReadings(@PathVariable Long id) {
        return readingService.findByBook(id);
    }

    @PostMapping("/{id}/readings")
    @ResponseStatus(HttpStatus.CREATED)
    public ReadingDto addReading(@PathVariable Long id, @RequestBody ReadingDto reading) {
        return readingService.create(id, reading);
    }
}
