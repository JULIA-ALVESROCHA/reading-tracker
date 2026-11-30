package br.edu.unifal.readingtracker.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** JSON shape of a theme, same as seed.json: { id, name }. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ThemeDto(Long id, String name) {
}
