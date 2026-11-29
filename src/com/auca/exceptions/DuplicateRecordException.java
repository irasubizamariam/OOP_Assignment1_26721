package com.auca.exceptions;

/** Specialised ValidationException: DuplicateRecordException. */
public class DuplicateRecordException extends ValidationException {
    private static final long serialVersionUID = 1L;
    public DuplicateRecordException(String message) { super(message); }
}
