package com.auca.exceptions;

/** Specialised ValidationException: InvalidTaxPeriodException. */
public class InvalidTaxPeriodException extends ValidationException {
    private static final long serialVersionUID = 1L;
    public InvalidTaxPeriodException(String message) { super(message); }
}
