package com.aidevplatform.ai.embedding;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingServiceImpl implements EmbeddingService {

    private final EmbeddingModel embeddingModel;

    @Override
    public Embedding embed(String text) {
        return embeddingModel.embed(text).content();
    }

    @Override
    public List<Embedding> embedBatch(List<String> texts) {
        return texts.stream()
                .map(this::embed)
                .collect(Collectors.toList());
    }
}
