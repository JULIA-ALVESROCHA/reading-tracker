package br.edu.unifal.readingtracker.mapper;

import br.edu.unifal.readingtracker.dto.AuthorDto;
import br.edu.unifal.readingtracker.dto.BookDto;
import br.edu.unifal.readingtracker.dto.CountryDto;
import br.edu.unifal.readingtracker.dto.ReadingDto;
import br.edu.unifal.readingtracker.dto.ThemeDto;
import br.edu.unifal.readingtracker.model.Author;
import br.edu.unifal.readingtracker.model.Book;
import br.edu.unifal.readingtracker.model.Country;
import br.edu.unifal.readingtracker.model.Reading;
import br.edu.unifal.readingtracker.model.Theme;
import java.time.LocalDate;

/**
 * Turns JPA entities into DTOs. The API never sends entities directly, so the JSON
 * keeps the seed.json shape (authorIds, themeIds, bookId, countryId) and has no loops.
 */
public final class DtoMapper {

    private DtoMapper() {
    }

    public static CountryDto toDto(Country country) {
        return new CountryDto(country.getId(), country.getName());
    }

    public static ThemeDto toDto(Theme theme) {
        return new ThemeDto(theme.getId(), theme.getName());
    }

    public static AuthorDto toDto(Author author) {
        return new AuthorDto(
                author.getId(),
                author.getName(),
                author.getCountry() == null ? null : author.getCountry().getId(),
                format(author.getBirthDate()),
                format(author.getDeathDate()));
    }

    public static BookDto toDto(Book book) {
        return new BookDto(
                book.getId(),
                book.getTitle(),
                book.getAuthors().stream().map(Author::getId).toList(),
                book.getPublicationYear(),
                book.getForm(),
                book.getMode(),
                book.getContent(),
                book.getThemes().stream().map(Theme::getId).toList());
    }

    public static ReadingDto toDto(Reading reading) {
        return new ReadingDto(
                reading.getId(),
                reading.getBook().getId(),
                reading.getStatus(),
                reading.getYearRead(),
                reading.getGrade(),
                reading.getRecommendedBy(),
                reading.getPriority(),
                reading.getNotes());
    }

    private static String format(LocalDate date) {
        return date == null ? null : date.toString();
    }
}
