package edu.platform.exception;

/** Курсқа жазылу/жазылудан бас тарту қатесі. */
public class EnrollmentException extends EduException {
    public EnrollmentException(String message) { super(message); }
    public EnrollmentException(String message, Throwable cause) { super(message, cause); }
}
