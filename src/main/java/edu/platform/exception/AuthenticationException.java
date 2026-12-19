package edu.platform.exception;

/** Логин немесе құпиясөз қате болғанда. */
public class AuthenticationException extends EduException {
    public AuthenticationException(String message) { super(message); }
    public AuthenticationException(String message, Throwable cause) { super(message, cause); }
}
