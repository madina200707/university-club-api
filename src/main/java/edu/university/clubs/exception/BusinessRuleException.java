package edu.university.clubs.exception;

/**
 * Thrown when a request is well-formed but breaks a rule of the club domain
 * (already a member, club is full, second president, ...). Mapped to 409 Conflict.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
