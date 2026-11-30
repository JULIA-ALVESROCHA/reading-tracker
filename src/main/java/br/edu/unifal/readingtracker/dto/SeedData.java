package br.edu.unifal.readingtracker.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/** The whole seed.json file: five arrays that refer to each other by ID. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SeedData(
        List<CountryDto> countries,
        List<AuthorDto> authors,
        List<ThemeDto> themes,
        List<BookDto> books,
        List<ReadingDto> readings) {
}
