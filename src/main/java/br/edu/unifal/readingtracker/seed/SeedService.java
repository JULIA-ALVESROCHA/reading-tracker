package br.edu.unifal.readingtracker.seed;

import br.edu.unifal.readingtracker.dto.AuthorDto;
import br.edu.unifal.readingtracker.dto.BookDto;
import br.edu.unifal.readingtracker.dto.CountryDto;
import br.edu.unifal.readingtracker.dto.ReadingDto;
import br.edu.unifal.readingtracker.dto.SeedData;
import br.edu.unifal.readingtracker.dto.ThemeDto;
import br.edu.unifal.readingtracker.model.Author;
import br.edu.unifal.readingtracker.model.Book;
import br.edu.unifal.readingtracker.model.Country;
import br.edu.unifal.readingtracker.model.Reading;
import br.edu.unifal.readingtracker.model.Theme;
import br.edu.unifal.readingtracker.repository.AuthorRepository;
import br.edu.unifal.readingtracker.repository.BookRepository;
import br.edu.unifal.readingtracker.repository.CountryRepository;
import br.edu.unifal.readingtracker.repository.ReadingRepository;
import br.edu.unifal.readingtracker.repository.ThemeRepository;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * Loads src/main/resources/seed.json into the database (FR-07).
 * Seed IDs are not copied: the database generates new IDs, and a Map per array
 * links each seed ID to the saved entity, so references (authorIds, bookId...) still work.
 */
@Service
public class SeedService {

    private static final String SEED_FILE = "seed.json";

    private final CountryRepository countryRepository;
    private final ThemeRepository themeRepository;
    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final ReadingRepository readingRepository;

    // Jackson 3 (Spring Boot 4): ObjectMapper comes from tools.jackson.databind.
    private final ObjectMapper objectMapper = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    public SeedService(CountryRepository countryRepository, ThemeRepository themeRepository,
                       AuthorRepository authorRepository, BookRepository bookRepository,
                       ReadingRepository readingRepository) {
        this.countryRepository = countryRepository;
        this.themeRepository = themeRepository;
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
        this.readingRepository = readingRepository;
    }

    /** True when the database has no data yet (first run). */
    @Transactional(readOnly = true)
    public boolean isEmpty() {
        return countryRepository.count() == 0;
    }

    /** Reset data (POST /api/reset): deletes everything, then loads the seed again. */
    @Transactional
    public void reset() {
        // Children first, so no row points to a deleted row.
        readingRepository.deleteAll();
        bookRepository.deleteAll();
        authorRepository.deleteAll();
        themeRepository.deleteAll();
        countryRepository.deleteAll();
        // Run the deletes now, before the inserts of the new seed.
        readingRepository.flush();
        loadSeed();
    }

    /** Inserts in the order countries, themes, authors, books, readings. */
    @Transactional
    public void loadSeed() {
        SeedData seed = readSeedFile();

        Map<Long, Country> countries = new HashMap<>();
        for (CountryDto dto : list(seed.countries())) {
            countries.put(dto.id(), countryRepository.save(new Country(dto.name())));
        }

        Map<Long, Theme> themes = new HashMap<>();
        for (ThemeDto dto : list(seed.themes())) {
            themes.put(dto.id(), themeRepository.save(new Theme(dto.name())));
        }

        Map<Long, Author> authors = new HashMap<>();
        for (AuthorDto dto : list(seed.authors())) {
            Author author = new Author();
            author.setName(dto.name());
            author.setCountry(dto.countryId() == null ? null : countries.get(dto.countryId()));
            author.setBirthDate(dto.birthDate() == null ? null : LocalDate.parse(dto.birthDate()));
            author.setDeathDate(dto.deathDate() == null ? null : LocalDate.parse(dto.deathDate()));
            authors.put(dto.id(), authorRepository.save(author));
        }

        Map<Long, Book> books = new HashMap<>();
        for (BookDto dto : list(seed.books())) {
            Book book = new Book();
            book.setTitle(dto.title());
            book.setAuthors(list(dto.authorIds()).stream().map(authors::get).toList());
            book.setPublicationYear(dto.publicationYear());
            book.setForm(dto.form());
            book.setMode(dto.mode());
            book.setContent(dto.content());
            book.setThemes(list(dto.themeIds()).stream().map(themes::get).toList());
            books.put(dto.id(), bookRepository.save(book));
        }

        for (ReadingDto dto : list(seed.readings())) {
            Reading reading = new Reading();
            reading.setBook(books.get(dto.bookId()));
            reading.setStatus(dto.status());
            reading.setYearRead(dto.yearRead());
            reading.setGrade(dto.grade());
            reading.setRecommendedBy(dto.recommendedBy());
            reading.setPriority(dto.priority());
            reading.setNotes(dto.notes());
            readingRepository.save(reading);
        }
    }

    private SeedData readSeedFile() {
        try (InputStream in = new ClassPathResource(SEED_FILE).getInputStream()) {
            return objectMapper.readValue(in, SeedData.class);
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not read " + SEED_FILE, ex);
        }
    }

    private static <T> List<T> list(List<T> values) {
        return values == null ? List.of() : values;
    }
}
