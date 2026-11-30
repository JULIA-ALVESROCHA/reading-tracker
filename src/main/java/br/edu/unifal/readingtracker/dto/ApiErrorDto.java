package br.edu.unifal.readingtracker.dto;

import java.util.List;

/**
 * Error body for 400, 404 and 409 responses (Section 7):
 * { "status": 400, "message": "Validation failed", "errors": [ { field, message } ] }.
 * 404 and 409 use the same shape with an empty errors list.
 */
public record ApiErrorDto(int status, String message, List<FieldErrorDto> errors) {
}
