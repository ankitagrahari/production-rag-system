package org.backendbrilliance.rag.exception;

public class RetrievalException extends RagException{

    public RetrievalException(String message) {
        super(message);
    }

    public RetrievalException(String message, Throwable cause) {
        super(message, cause);
    }
}
