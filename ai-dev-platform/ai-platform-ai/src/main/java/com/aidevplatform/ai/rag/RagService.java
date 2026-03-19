package com.aidevplatform.ai.rag;

import java.util.List;

/**
 * RAG 检索服务接口 — 企业知识库检索增强生成。
 */
public interface RagService {

    String retrieve(String query, int topK);

    List<RagChunk> retrieveChunks(String query, int topK);

    void indexDocument(String title, String content, String category);

    void deleteDocument(String vectorId);
}
