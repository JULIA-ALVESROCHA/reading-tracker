package br.edu.unifal.readingtracker.exception;

/** A record with the requested ID does not exist. Becomes a 404 response. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
