package br.edu.unifal.readingtracker.service;

import static br.edu.unifal.readingtracker.service.DomainRules.add;
import static br.edu.unifal.readingtracker.service.DomainRules.checkLength;
import static br.edu.unifal.readingtracker.service.DomainRules.checkYear;
import static br.edu.unifal.readingtracker.service.DomainRules.clean;
import static br.edu.unifal.readingtracker.service.DomainRules.throwIfInvalid;

import br.edu.unifal.readingtracker.dto.BookDto;
import br.edu.unifal.readingtracker.dto.FieldErrorDto;
import br.edu.unifal.readingtracker.exception.NotFoundException;
import br.edu.unifal.readingtracker.mapper.DtoMapper;
import br.edu.unifal.readingtracker.model.Author;
import br.edu.unifal.readingtracker.model.Book;
import br.edu.unifal.readingtracker.model.Reading;
import br.edu.unifal.readingtracker.model.Theme;
import br.edu.unifal.readingtracker.repository.AuthorRepository;
import br.edu.unifal.readingtracker.repository.BookRepository;
import br.edu.unifal.readingtracker.repository.ReadingRepository;
import br.edu.unifal.readingtracker.repository.ThemeRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business rules for books (FR-02, FR-03 cascade delete and the Book rules of Section 4). */
@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final ThemeRepository themeRepository;
    private final ReadingRepository readingRepository;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository,
                       ThemeRepository themeRepository, ReadingRepository readingRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.themeRepository = themeRepository;
        this.readingRepository = readingRepository;
    }

    @Transactional(readOnly = true)
    public List<BookDto> findAll() {
        return bookRepository.findAll(Sort.by("id")).stream().map(DtoMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public BookDto findById(Long id) {
        return DtoMapper.toDto(getBook(id));
    }

    @Transactional
    public BookDto create(BookDto dto) {
        Book book = new Book();
        apply(book, dto, List.of());
        return DtoMapper.toDto(bookRepository.save(book));
    }

    @Transactional
    public BookDto update(Long id, BookDto dto) {
        Book book = getBook(id);
        apply(book, dto, readingRepository.findByBookIdOrderByIdAsc(id));
        return DtoMapper.toDto(book);
    }

    /** Deletes the book and all of its readings (the frontend asks the user to confirm first). */
    @Transactional
    public void delete(Long id) {
        Book book = getBook(id);
        readingRepository.deleteAll(readingRepository.findByBookIdOrderByIdAsc(id));
        bookRepository.delete(book);
    }

    /** Used by ReadingService: loads a book or throws 404. */
    Book getBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Book " + id + " not found"));
    }

    /** Validates the DTO and copies it into the entity. Invalid data is never saved. */
    private void apply(Book book, BookDto dto, List<Reading> readings) {
        List<FieldErrorDto> errors = new ArrayList<>();

        String title = clean(dto.title());
        if (title == null) {
            add(errors, "title", "Title is required");
        } else {
            checkLength(errors, "title", title, DomainRules.MAX_TEXT);
        }

        List<Author> authors = resolve(errors, "authorIds", dto.authorIds(), authorRepository::findById,
                "Select authors from the existing list", "This author is already selected");

        Integer year = dto.publicationYear();
        if (checkYear(errors, "publicationYear", year) && year != null) {
            // The publication year cannot be later than any year this book was read.
            Optional<Integer> earliestRead = readings.stream()
                    .map(Reading::getYearRead)
                    .filter(Objects::nonNull)
                    .min(Integer::compare);
            if (earliestRead.isPresent() && earliestRead.get() < year) {
                add(errors, "publicationYear",
                        "Publication year cannot be after a year read of this book (" + earliestRead.get() + ")");
            }
        }

        String form = clean(dto.form());
        if (form != null && !DomainRules.FORMS.contains(form)) {
            add(errors, "form", "Choose a form from the list");
        }
        String mode = clean(dto.mode());
        if (mode != null && !DomainRules.MODES.contains(mode)) {
            add(errors, "mode", "Choose a mode from the list");
        }
        String content = clean(dto.content());
        if (content != null && !DomainRules.CONTENTS.contains(content)) {
            add(errors, "content", "Choose a content type from the list");
        }

        List<Theme> themes = resolve(errors, "themeIds", dto.themeIds(), themeRepository::findById,
                "Unknown theme", "This theme is already selected");

        throwIfInvalid(errors);

        book.setTitle(title);
        book.setAuthors(authors);
        book.setPublicationYear(year);
        book.setForm(form);
        book.setMode(mode);
        book.setContent(content);
        book.setThemes(themes);
    }

    /**
     * Turns a list of IDs into existing records, keeping the order.
     * Every ID must exist and appear only once; records are never created here.
     */
    private <T> List<T> resolve(List<FieldErrorDto> errors, String field, List<Long> ids,
                                Function<Long, Optional<T>> finder, String unknownMessage, String duplicateMessage) {
        List<T> records = new ArrayList<>();
        if (ids == null) {
            return records;
        }
        for (Long id : ids) {
            Optional<T> record = id == null ? Optional.empty() : finder.apply(id);
            if (record.isEmpty()) {
                add(errors, field, unknownMessage);
                return records;
            }
            records.add(record.get());
        }
        if (new HashSet<>(ids).size() != ids.size()) {
            add(errors, field, duplicateMessage);
        }
        return records;
    }
}
