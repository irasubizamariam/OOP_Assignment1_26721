package com.auca.exceptions;

/** Thrown when a referenced record does not exist yet; carries the kind of prerequisite so the form can offer to register it. */
public class PrerequisiteMissingException extends ValidationException {
    private static final long serialVersionUID = 1L;
    private final String prerequisite;
    public PrerequisiteMissingException(String message, String prerequisite) {
        super(message);
        this.prerequisite = prerequisite;
    }
    public String getPrerequisite() { return prerequisite; }
}
