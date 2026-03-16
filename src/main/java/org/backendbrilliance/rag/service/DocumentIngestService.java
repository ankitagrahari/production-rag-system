package org.backendbrilliance.rag.service;

import org.backendbrilliance.rag.model.Chunk;
import org.backendbrilliance.rag.model.Document;

import java.util.List;

public interface DocumentIngestService {

    void ingestDocument(Document document);

    List<Chunk> chunkText(String text);

    List<Float[]> embedChunks(List<Chunk> chunks);
}
