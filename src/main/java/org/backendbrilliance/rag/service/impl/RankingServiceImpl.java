package org.backendbrilliance.rag.service.impl;

import org.backendbrilliance.rag.model.Chunk;
import org.backendbrilliance.rag.service.RankingService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RankingServiceImpl implements RankingService {
    @Override
    public List<Chunk> rerank(String query, List<Chunk> chunks, int topK) {
        return List.of();
    }

    @Override
    public double scoreRelevance(String query, Chunk chunk) {
        return 0;
    }
}
