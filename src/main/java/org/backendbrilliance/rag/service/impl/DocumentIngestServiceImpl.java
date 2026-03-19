package org.backendbrilliance.rag.service.impl;

import org.backendbrilliance.rag.model.Chunk;
import org.backendbrilliance.rag.model.Document;
import org.backendbrilliance.rag.service.DocumentIngestService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentIngestServiceImpl implements DocumentIngestService {
    @Override
    public int ingestDocument(Document document) {
        return 0;
    }

    @Override
    public List<Chunk> chunkText(String text, int chunkSize, int overlap) {
        return List.of();
    }

    @Override
    public float[] embed(String text) {
        return new float[0];
    }

    @Override
    public List<float[]> embedBatch(List<String> texts) {
        return List.of();
    }

    @Override
    public void storeInVectorDb(Chunk chunk) {

    }

    @Override
    public void indexInBm25(Chunk chunk) {

    }
}
