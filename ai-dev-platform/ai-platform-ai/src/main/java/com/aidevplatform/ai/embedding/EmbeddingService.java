package com.aidevplatform.ai.embedding;

import dev.langchain4j.data.embedding.Embedding;

import java.util.List;

public interface EmbeddingService {

    Embedding embed(String text);

    List<Embedding> embedBatch(List<String> texts);
}
