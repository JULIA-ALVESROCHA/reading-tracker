package br.edu.unifal.readingtracker.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/** JSON shape of a book, same as seed.json. Authors and themes are referenced by ID. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record BookDto(
        Long id,
        String title,
        List<Long> authorIds,
        Integer publicationYear,
        String form,
        String mode,
        String content,
        List<Long> themeIds) {
}
