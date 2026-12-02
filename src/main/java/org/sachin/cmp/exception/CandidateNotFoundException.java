package org.sachin.cmp.exception;

public class CandidateNotFoundException
        extends RuntimeException {

    public CandidateNotFoundException(Long id) {
        super("Candidate not found with ID: " + id);
    }
}
