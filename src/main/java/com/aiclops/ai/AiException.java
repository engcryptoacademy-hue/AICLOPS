package com.aiclops.ai;

/** Raised when the optional AI request fails. The rule-based result is still valid. */
public class AiException extends Exception {

    public AiException(String message) {
        super(message);
    }
}
