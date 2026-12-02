package org.sachin.cmp.exception;

public class DuplicateEmailException
        extends RuntimeException {

    public DuplicateEmailException() {
        super("A candidate with this email already exists.");
    }

    public DuplicateEmailException(Throwable cause) {
        super("A candidate with this email already exists.", cause);
    }
}
