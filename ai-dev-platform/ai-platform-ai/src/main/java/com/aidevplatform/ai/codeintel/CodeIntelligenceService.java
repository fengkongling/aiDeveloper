package com.aidevplatform.ai.codeintel;

/**
 * 代码智能引擎 — 理解整个代码库的核心服务。
 * 功能：代码解析 → AST → Repo Map → 向量化 → 代码检索
 */
public interface CodeIntelligenceService {

    /**
     * 获取项目的 Repo Map（代码关系图：类、方法、依赖）
     */
    String getRepoMap(Long projectId);

    /**
     * 基于语义检索项目中的相关代码片段
     */
    String retrieveRelevantCode(Long projectId, String context);

    /**
     * 索引项目代码库（解析 + 向量化）
     */
    void indexRepository(Long projectId, String repoPath);

    /**
     * 增量更新：只索引变更的文件
     */
    void incrementalIndex(Long projectId, String commitHash);
}
