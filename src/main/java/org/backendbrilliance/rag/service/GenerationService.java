package org.backendbrilliance.rag.service;

import org.backendbrilliance.rag.model.Chunk;
import org.backendbrilliance.rag.model.GenerationMetrics;

import java.util.List;

public interface GenerationService {

    String generate(String query, List<Chunk> context);

    GenerationMetrics getMetrics();
}
