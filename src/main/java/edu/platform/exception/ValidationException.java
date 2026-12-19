package edu.platform.exception;

/** Енгізілген деректер дұрыс емес болғанда. */
public class ValidationException extends EduException {
    public ValidationException(String message) { super(message); }
    public ValidationException(String message, Throwable cause) { super(message, cause); }
}
