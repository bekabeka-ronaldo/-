package edu.platform.exception;

/** Платформаның базалық тексерілетін ерекше жағдайы. */
public class EduException extends Exception {
    public EduException(String message) { super(message); }
    public EduException(String message, Throwable cause) { super(message, cause); }
}
