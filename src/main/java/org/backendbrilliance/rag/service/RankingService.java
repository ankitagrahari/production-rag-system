package org.backendbrilliance.rag.service;

import org.backendbrilliance.rag.model.Chunk;

import java.util.List;

public interface RankingService {

    List<Chunk> rerank(String query, List<Chunk> chunks, int topK);
}
