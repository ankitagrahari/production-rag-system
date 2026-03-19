package org.backendbrilliance.rag.service;

import org.backendbrilliance.rag.model.Chunk;
import org.backendbrilliance.rag.model.Document;

import java.util.List;

/**
 * Service for ingesting and processing documents
 * Handles: text extraction, chunking, embedding, storage
 */
public interface DocumentIngestService {

    /**
     * Ingest a document
     * @param document Document to ingest
     * @return Number of chunks created
     */
    int ingestDocument(Document document);

    /**
     * Chunk text into smaller pieces
     * @param text Input text
     * @param chunkSize Tokens per chunk
     * @param overlap Overlap between chunks
     * @return List of chunks
     */
    List<Chunk> chunkText(String text, int chunkSize, int overlap);

    /**
     * Embed text using embedding model
     * @param text Text to embed
     * @return Embedding vector
     */
    float[] embed(String text);

    /**
     * Embed multiple texts (batch)
     * @param texts Texts to embed
     * @return List of embeddings
     */
    List<float[]> embedBatch(List<String> texts);

    /**
     * Store document in vector DB
     * @param chunk Chunk to store
     */
    void storeInVectorDb(Chunk chunk);

    /**
     * Index document in BM25 search
     * @param chunk Chunk to index
     */
    void indexInBm25(Chunk chunk);
}
