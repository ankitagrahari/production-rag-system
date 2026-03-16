package org.backendbrilliance.rag.service;

import org.backendbrilliance.rag.model.Chunk;

import java.util.List;

public interface RetrievalService {

    List<Chunk> retrieve(String query, int topK);

    List<Chunk> hybridSearch(String query, int topK);
}
