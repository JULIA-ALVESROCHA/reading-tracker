package br.edu.unifal.readingtracker.exception;

import br.edu.unifal.readingtracker.dto.FieldErrorDto;
import java.util.List;

/** One or more fields broke a Section 4 rule. Becomes a 400 response listing each field. */
public class ValidationException extends RuntimeException {

    private final List<FieldErrorDto> errors;

    public ValidationException(List<FieldErrorDto> errors) {
        super("Validation failed");
        this.errors = List.copyOf(errors);
    }

    public List<FieldErrorDto> getErrors() {
        return errors;
    }
}
