package br.edu.unifal.readingtracker.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * JSON shape of an author, same as seed.json.
 * Dates are "YYYY-MM-DD" strings, so an invalid date becomes a field error instead of a parse failure.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AuthorDto(Long id, String name, Long countryId, String birthDate, String deathDate) {
}
