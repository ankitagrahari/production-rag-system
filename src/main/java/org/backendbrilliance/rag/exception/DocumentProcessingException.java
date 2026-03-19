package org.backendbrilliance.rag.exception;

public class DocumentProcessingException extends RagException{
    public DocumentProcessingException(String message) {
        super(message);
    }

    public DocumentProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
