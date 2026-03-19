package org.backendbrilliance.rag.service.impl;

import org.backendbrilliance.rag.model.Chunk;
import org.backendbrilliance.rag.service.RetrievalService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RetrievalServiceImpl implements RetrievalService {

    @Override
    public List<Chunk> retrieve(String query, int topK) {
        return List.of();
    }

    @Override
    public List<Chunk> vectorSearch(String query, int topK) {
        return List.of();
    }

    @Override
    public List<Chunk> bm25Search(String query, int topK) {
        return List.of();
    }

    @Override
    public boolean isHealthy() {
        return false;
    }
}
