package edu.platform.exception;

/** Дерекқормен жұмыс кезіндегі (SQL) қате. */
public class DataAccessException extends EduException {
    public DataAccessException(String message) { super(message); }
    public DataAccessException(String message, Throwable cause) { super(message, cause); }
}
