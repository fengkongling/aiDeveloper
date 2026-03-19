package com.aidevplatform.api.controller;

import com.aidevplatform.ai.rag.RagChunk;
import com.aidevplatform.ai.rag.RagService;
import com.aidevplatform.api.dto.request.IndexKnowledgeRequest;
import com.aidevplatform.common.model.Result;
import com.aidevplatform.domain.entity.KnowledgeDocument;
import com.aidevplatform.domain.repository.KnowledgeDocumentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * RAG 知识库管理接口 — 管理企业规范、编码标准、历史项目等知识文档。
 */
@Tag(name = "知识库", description = "RAG知识库管理")
@RestController
@RequestMapping("/api/v1/knowledge")
@RequiredArgsConstructor
public class KnowledgeController {

    private final RagService ragService;
    private final KnowledgeDocumentRepository knowledgeDocumentRepository;

    @Operation(summary = "添加知识文档并索引")
    @PostMapping
    public Result<KnowledgeDocument> addDocument(@Valid @RequestBody IndexKnowledgeRequest request) {
        ragService.indexDocument(request.getTitle(), request.getContent(), request.getCategory());

        KnowledgeDocument doc = new KnowledgeDocument();
        doc.setTitle(request.getTitle());
        doc.setContent(request.getContent());
        doc.setCategory(request.getCategory());
        doc.setIndexed(true);
        knowledgeDocumentRepository.insert(doc);

        return Result.ok(doc);
    }

    @Operation(summary = "检索知识库")
    @GetMapping("/search")
    public Result<List<RagChunk>> search(@RequestParam String query,
                                          @RequestParam(defaultValue = "5") int topK) {
        return Result.ok(ragService.retrieveChunks(query, topK));
    }

    @Operation(summary = "知识文档列表")
    @GetMapping
    public Result<List<KnowledgeDocument>> list() {
        return Result.ok(knowledgeDocumentRepository.selectList(null));
    }
}
