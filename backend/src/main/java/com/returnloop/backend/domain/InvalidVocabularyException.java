package com.returnloop.backend.domain;

/** Thrown when a categorical field's value is not in its controlled vocabulary. */
public class InvalidVocabularyException extends RuntimeException {
    public InvalidVocabularyException(String message) {
        super(message);
    }
}
