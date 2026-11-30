package br.edu.unifal.readingtracker.service;

import static br.edu.unifal.readingtracker.service.DomainRules.add;
import static br.edu.unifal.readingtracker.service.DomainRules.checkLength;
import static br.edu.unifal.readingtracker.service.DomainRules.clean;
import static br.edu.unifal.readingtracker.service.DomainRules.parseDate;
import static br.edu.unifal.readingtracker.service.DomainRules.throwIfInvalid;

import br.edu.unifal.readingtracker.dto.AuthorDto;
import br.edu.unifal.readingtracker.dto.FieldErrorDto;
import br.edu.unifal.readingtracker.exception.ConflictException;
import br.edu.unifal.readingtracker.exception.NotFoundException;
import br.edu.unifal.readingtracker.mapper.DtoMapper;
import br.edu.unifal.readingtracker.model.Author;
import br.edu.unifal.readingtracker.model.Book;
import br.edu.unifal.readingtracker.model.Country;
import br.edu.unifal.readingtracker.repository.AuthorRepository;
import br.edu.unifal.readingtracker.repository.BookRepository;
import br.edu.unifal.readingtracker.repository.CountryRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business rules for authors (FR-01 and the Author rules of Section 4). */
@Service
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final CountryRepository countryRepository;
    private final BookRepository bookRepository;

    public AuthorService(AuthorRepository authorRepository, CountryRepository countryRepository,
                         BookRepository bookRepository) {
        this.authorRepository = authorRepository;
        this.countryRepository = countryRepository;
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public List<AuthorDto> findAll() {
        return authorRepository.findAll(Sort.by("id")).stream().map(DtoMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public AuthorDto findById(Long id) {
        return DtoMapper.toDto(getAuthor(id));
    }

    @Transactional
    public AuthorDto create(AuthorDto dto) {
        Author author = new Author();
        apply(author, dto, null);
        return DtoMapper.toDto(authorRepository.save(author));
    }

    @Transactional
    public AuthorDto update(Long id, AuthorDto dto) {
        Author author = getAuthor(id);
        apply(author, dto, id);
        return DtoMapper.toDto(author);
    }

    /** An author linked to a book cannot be deleted: 409 with a message naming the books. */
    @Transactional
    public void delete(Long id) {
        Author author = getAuthor(id);
        List<Book> linked = bookRepository.findByAuthorsIdOrderByTitleAsc(id);
        if (!linked.isEmpty()) {
            String titles = linked.stream().map(Book::getTitle).collect(Collectors.joining(", "));
            String books = linked.size() == 1 ? "book" : "books";
            throw new ConflictException("Author is linked to " + linked.size() + " " + books + ": " + titles);
        }
        authorRepository.delete(author);
    }

    /** Validates the DTO and copies it into the entity. Invalid data is never saved. */
    private void apply(Author author, AuthorDto dto, Long currentId) {
        List<FieldErrorDto> errors = new ArrayList<>();
        LocalDate today = LocalDate.now();

        String name = clean(dto.name());
        if (name == null) {
            add(errors, "name", "Name is required");
        } else {
            checkLength(errors, "name", name, DomainRules.MAX_TEXT);
        }

        Country country = null;
        if (dto.countryId() != null) {
            country = countryRepository.findById(dto.countryId()).orElse(null);
            if (country == null) {
                add(errors, "countryId", "Choose a country from the list");
            }
        }

        LocalDate birth = parseDate(errors, "birthDate", clean(dto.birthDate()));
        if (birth != null && birth.isAfter(today)) {
            add(errors, "birthDate", "Birth date cannot be in the future");
            birth = null;
        }
        LocalDate death = parseDate(errors, "deathDate", clean(dto.deathDate()));
        if (death != null) {
            if (death.isAfter(today)) {
                add(errors, "deathDate", "Death date cannot be in the future");
            } else if (birth != null && !death.isAfter(birth)) {
                add(errors, "deathDate", "Death date must be after the birth date");
            }
        }
        throwIfInvalid(errors);

        // Unique name, ignoring upper/lower case: 409 Conflict.
        authorRepository.findFirstByNameIgnoreCase(name)
                .filter(other -> !other.getId().equals(currentId))
                .ifPresent(other -> {
                    throw new ConflictException("An author with this name already exists");
                });

        author.setName(name);
        author.setCountry(country);
        author.setBirthDate(birth);
        author.setDeathDate(death);
    }

    private Author getAuthor(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Author " + id + " not found"));
    }
}
