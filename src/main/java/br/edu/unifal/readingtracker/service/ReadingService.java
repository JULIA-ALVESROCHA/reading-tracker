package br.edu.unifal.readingtracker.service;

import static br.edu.unifal.readingtracker.service.DomainRules.add;
import static br.edu.unifal.readingtracker.service.DomainRules.checkLength;
import static br.edu.unifal.readingtracker.service.DomainRules.checkYear;
import static br.edu.unifal.readingtracker.service.DomainRules.clean;
import static br.edu.unifal.readingtracker.service.DomainRules.throwIfInvalid;

import br.edu.unifal.readingtracker.dto.FieldErrorDto;
import br.edu.unifal.readingtracker.dto.ReadingDto;
import br.edu.unifal.readingtracker.exception.NotFoundException;
import br.edu.unifal.readingtracker.mapper.DtoMapper;
import br.edu.unifal.readingtracker.model.Book;
import br.edu.unifal.readingtracker.model.Reading;
import br.edu.unifal.readingtracker.repository.BookRepository;
import br.edu.unifal.readingtracker.repository.ReadingRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business rules for readings (FR-03, FR-04 status workflow and the Reading rules of Section 4). */
@Service
public class ReadingService {

    private final ReadingRepository readingRepository;
    private final BookRepository bookRepository;
    private final BookService bookService;

    public ReadingService(ReadingRepository readingRepository, BookRepository bookRepository,
                          BookService bookService) {
        this.readingRepository = readingRepository;
        this.bookRepository = bookRepository;
        this.bookService = bookService;
    }

    /** All readings, for the reading log. The frontend sorts them (FR-05). */
    @Transactional(readOnly = true)
    public List<ReadingDto> findAll() {
        return readingRepository.findAll(Sort.by("id")).stream().map(DtoMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ReadingDto findById(Long id) {
        return DtoMapper.toDto(getReading(id));
    }

    /** Readings of one book. 404 if the book does not exist. */
    @Transactional(readOnly = true)
    public List<ReadingDto> findByBook(Long bookId) {
        bookService.getBook(bookId);
        return readingRepository.findByBookIdOrderByIdAsc(bookId).stream().map(DtoMapper::toDto).toList();
    }

    /** Adds a reading to a book (POST /api/books/{bookId}/readings). */
    @Transactional
    public ReadingDto create(Long bookId, ReadingDto dto) {
        Book book = bookService.getBook(bookId);
        Reading reading = new Reading();
        apply(reading, dto, book);
        return DtoMapper.toDto(readingRepository.save(reading));
    }

    @Transactional
    public ReadingDto update(Long id, ReadingDto dto) {
        Reading reading = getReading(id);
        List<FieldErrorDto> errors = new ArrayList<>();
        Book book = reading.getBook();
        // The body may move the reading to another book; that book must exist.
        if (dto.bookId() != null && !dto.bookId().equals(book.getId())) {
            book = bookRepository.findById(dto.bookId()).orElse(null);
            if (book == null) {
                add(errors, "bookId", "Book does not exist");
                throwIfInvalid(errors);
            }
        }
        apply(reading, dto, book);
        return DtoMapper.toDto(reading);
    }

    @Transactional
    public void delete(Long id) {
        readingRepository.delete(getReading(id));
    }

    /** Validates the DTO against the status rules and copies it into the entity. */
    private void apply(Reading reading, ReadingDto dto, Book book) {
        List<FieldErrorDto> errors = new ArrayList<>();

        String status = clean(dto.status());
        String yearRule = status == null ? null : DomainRules.YEAR_READ_RULE.get(status);
        if (status == null) {
            add(errors, "status", "Status is required");
        } else if (yearRule == null) {
            add(errors, "status", "Choose a status from the list");
        }

        // Year read: required for Read, optional for Abandoned, empty otherwise.
        Integer yearRead = dto.yearRead();
        if ("required".equals(yearRule) && yearRead == null) {
            add(errors, "yearRead", "Year read is required when status is Read");
        } else if ("none".equals(yearRule) && yearRead != null) {
            add(errors, "yearRead", "Year read must be empty when status is " + status);
        } else if (yearRead != null && checkYear(errors, "yearRead", yearRead)) {
            Integer published = book.getPublicationYear();
            if (published != null && yearRead < published) {
                add(errors, "yearRead",
                        "Year read cannot be earlier than the publication year (" + published + ")");
            }
        }

        // Grade: only for Read or Abandoned, 0.0 to 10.0 in steps of 0.5.
        Double grade = dto.grade();
        if (grade != null) {
            boolean gradeAllowed = DomainRules.READ.equals(status) || DomainRules.ABANDONED.equals(status);
            if (yearRule != null && !gradeAllowed) {
                add(errors, "grade", "Grade is only allowed when status is Read or Abandoned");
            } else if (grade < 0 || grade > 10 || grade * 2 != Math.floor(grade * 2)) {
                add(errors, "grade", "Grade must be between 0.0 and 10.0 in steps of 0.5");
            }
        }

        // Priority: only for Want to read. Leaving Want to read clears it (the frontend sends null).
        String priority = clean(dto.priority());
        if (priority != null) {
            if (yearRule != null && !DomainRules.WANT_TO_READ.equals(status)) {
                add(errors, "priority", "Priority is only allowed when status is Want to read");
            } else if (!DomainRules.PRIORITIES.contains(priority)) {
                add(errors, "priority", "Choose a priority from the list");
            }
        }

        String recommendedBy = clean(dto.recommendedBy());
        checkLength(errors, "recommendedBy", recommendedBy, DomainRules.MAX_TEXT);
        String notes = clean(dto.notes());
        checkLength(errors, "notes", notes, DomainRules.MAX_NOTES);

        throwIfInvalid(errors);

        reading.setBook(book);
        reading.setStatus(status);
        reading.setYearRead(yearRead);
        reading.setGrade(grade);
        reading.setRecommendedBy(recommendedBy);
        reading.setPriority(priority);
        reading.setNotes(notes);
    }

    private Reading getReading(Long id) {
        return readingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Reading " + id + " not found"));
    }
}
