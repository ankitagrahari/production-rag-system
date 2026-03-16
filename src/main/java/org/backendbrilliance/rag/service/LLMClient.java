package org.backendbrilliance.rag.service;

public interface LLMClient {

    String generate(String prompt);

    long estimateTokens(String prompt);
}
