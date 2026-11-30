package br.edu.unifal.readingtracker.dto;

/** One invalid field and the reason, e.g. { "field": "yearRead", "message": "..." }. */
public record FieldErrorDto(String field, String message) {
}
