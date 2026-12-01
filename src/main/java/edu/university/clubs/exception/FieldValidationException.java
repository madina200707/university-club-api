package edu.university.clubs.exception;

import java.util.Map;

/**
 * Validation that cannot be expressed with a single annotation (e.g. endsAt must be after startsAt).
 * Mapped to 400 with the offending field in fieldErrors.
 */
public class FieldValidationException extends RuntimeException {

    private final Map<String, String> fieldErrors;

    public FieldValidationException(String field, String message) {
        super("Validation failed");
        this.fieldErrors = Map.of(field, message);
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
