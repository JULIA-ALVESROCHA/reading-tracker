package br.edu.unifal.readingtracker.exception;

/** The request conflicts with existing data (duplicate name, linked author). Becomes a 409 response. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
