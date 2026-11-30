package br.edu.unifal.readingtracker.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** JSON shape of a reading, same as seed.json. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ReadingDto(
        Long id,
        Long bookId,
        String status,
        Integer yearRead,
        Double grade,
        String recommendedBy,
        String priority,
        String notes) {
}
