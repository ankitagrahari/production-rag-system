package org.backendbrilliance.rag.exception;

public class GenerationException extends RagException{
    public GenerationException(String message) {
        super(message);
    }

    public GenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
