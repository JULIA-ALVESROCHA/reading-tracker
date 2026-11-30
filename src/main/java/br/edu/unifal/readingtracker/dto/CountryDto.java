package br.edu.unifal.readingtracker.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** JSON shape of a country, same as seed.json: { id, name }. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CountryDto(Long id, String name) {
}
