package com.aidevplatform.ai.rag;

import com.aidevplatform.ai.embedding.EmbeddingService;
import com.aidevplatform.common.exception.BizException;
import com.aidevplatform.common.exception.ErrorCode;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * RAG 实现 — 基于 LangChain4j EmbeddingStore（Milvus）实现向量化检索。
 * 支持索引企业知识文档并在 Agent 执行时检索相关规范。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RagServiceImpl implements RagService {

    private final EmbeddingService embeddingService;
    private final EmbeddingStore<TextSegment> embeddingStore;

    @Override
    public String retrieve(String query, int topK) {
        List<RagChunk> chunks = retrieveChunks(query, topK);
        return chunks.stream()
                .map(RagChunk::getContent)
                .collect(Collectors.joining("\n\n---\n\n"));
    }

    @Override
    public List<RagChunk> retrieveChunks(String query, int topK) {
        try {
            Embedding queryEmbedding = embeddingService.embed(query);
            List<EmbeddingMatch<TextSegment>> matches =
                    embeddingStore.findRelevant(queryEmbedding, topK);

            return matches.stream()
                    .map(match -> RagChunk.builder()
                            .content(match.embedded().text())
                            .score(match.score())
                            .source(match.embedded().metadata().getString("source"))
                            .category(match.embedded().metadata().getString("category"))
                            .build())
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("RAG检索失败", e);
            throw new BizException(ErrorCode.RAG_ERROR, e);
        }
    }

    @Override
    public void indexDocument(String title, String content, String category) {
        try {
            List<String> chunks = splitIntoChunks(content, 500);
            for (String chunk : chunks) {
                Embedding embedding = embeddingService.embed(chunk);
                TextSegment segment = TextSegment.from(chunk,
                        Metadata.from("source", title).put("category", category));
                embeddingStore.add(embedding, segment);
            }
            log.info("文档已索引: title={}, chunks={}", title, chunks.size());
        } catch (Exception e) {
            log.error("文档索引失败: {}", title, e);
            throw new BizException(ErrorCode.VECTOR_DB_ERROR, e);
        }
    }

    @Override
    public void deleteDocument(String vectorId) {
        embeddingStore.removeAll();
        log.info("向量已删除: {}", vectorId);
    }

    private List<String> splitIntoChunks(String content, int chunkSize) {
        List<String> chunks = new java.util.ArrayList<>();
        String[] paragraphs = content.split("\n\n");
        StringBuilder current = new StringBuilder();

        for (String paragraph : paragraphs) {
            if (current.length() + paragraph.length() > chunkSize && !current.isEmpty()) {
                chunks.add(current.toString().trim());
                current = new StringBuilder();
            }
            current.append(paragraph).append("\n\n");
        }
        if (!current.isEmpty()) {
            chunks.add(current.toString().trim());
        }
        return chunks;
    }
}
