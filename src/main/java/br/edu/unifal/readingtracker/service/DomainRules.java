package br.edu.unifal.readingtracker.service;

import br.edu.unifal.readingtracker.dto.FieldErrorDto;
import br.edu.unifal.readingtracker.exception.ValidationException;
import java.time.LocalDate;
import java.time.Year;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/**
 * Controlled values and shared checks from Section 4.
 * The values and messages match the frontend (js/constants.js and js/strings.js).
 */
public final class DomainRules {

    public static final List<String> FORMS = List.of(
            "Novel", "Novella", "Short Story", "Short Story Collection", "Play",
            "Essay", "Treatise", "Diary", "Graphic Novel");
    public static final List<String> MODES = List.of("Prose", "Drama", "Poetry", "Sequential Art");
    public static final List<String> CONTENTS = List.of("Fiction", "Non-fiction");
    public static final List<String> STATUSES = List.of("Want to read", "Reading", "Paused", "Read", "Abandoned");
    public static final List<String> PRIORITIES = List.of("Low", "Medium", "High");

    public static final String WANT_TO_READ = "Want to read";
    public static final String READ = "Read";
    public static final String ABANDONED = "Abandoned";

    public static final int MAX_TEXT = 200;
    public static final int MAX_NOTES = 2000;

    /** What each status allows for year read: "required", "optional" or "none". */
    public static final Map<String, String> YEAR_READ_RULE = Map.of(
            "Want to read", "none",
            "Reading", "none",
            "Paused", "none",
            "Read", "required",
            "Abandoned", "optional");

    private DomainRules() {
    }

    /** Trims text; blank text becomes null (the same as an empty field in the form). */
    public static String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static int currentYear() {
        return Year.now().getValue();
    }

    public static void add(List<FieldErrorDto> errors, String field, String message) {
        errors.add(new FieldErrorDto(field, message));
    }

    public static void checkLength(List<FieldErrorDto> errors, String field, String value, int max) {
        if (value != null && value.length() > max) {
            add(errors, field, "Maximum " + max + " characters");
        }
    }

    /** Checks a year that must not be 0 and not in the future. Returns true if it is valid. */
    public static boolean checkYear(List<FieldErrorDto> errors, String field, Integer year) {
        if (year == null) {
            return true;
        }
        if (year == 0) {
            add(errors, field, "Year 0 does not exist (1 BC is followed by AD 1)");
            return false;
        }
        if (year > currentYear()) {
            add(errors, field, "Year cannot be in the future");
            return false;
        }
        return true;
    }

    /** Parses a "YYYY-MM-DD" date. Adds a field error and returns null if it is not a real date. */
    public static LocalDate parseDate(List<FieldErrorDto> errors, String field, String value) {
        if (value == null) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ex) {
            add(errors, field, "Enter a valid date");
            return null;
        }
    }

    /** Throws a 400 ValidationException when there is at least one error. */
    public static void throwIfInvalid(List<FieldErrorDto> errors) {
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
