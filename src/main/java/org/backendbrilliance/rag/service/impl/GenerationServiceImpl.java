package org.backendbrilliance.rag.service.impl;

import org.backendbrilliance.rag.model.Chunk;
import org.backendbrilliance.rag.model.GenerationMetrics;
import org.backendbrilliance.rag.service.GenerationService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GenerationServiceImpl implements GenerationService {
    @Override
    public String generate(String query, List<Chunk> chunks) {
        return "";
    }

    @Override
    public String generate(String systemPrompt, String query, List<Chunk> context) {
        return "";
    }

    @Override
    public GenerationMetrics getLastMetrics() {
        return null;
    }

    @Override
    public boolean isHealthy() {
        return false;
    }
}
