package com.aidevplatform.ai.codeintel;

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

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 代码智能引擎实现。
 *
 * 核心流程：
 * 1. Code Parser — 读取代码文件并按语义切分
 * 2. AST 解析 — 提取类/方法/依赖关系
 * 3. Repo Map — 构建代码关系图
 * 4. Vector Index — 向量化代码片段
 * 5. Code Retrieval — 语义检索相关代码
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CodeIntelligenceServiceImpl implements CodeIntelligenceService {

    private final EmbeddingService embeddingService;
    private final EmbeddingStore<TextSegment> embeddingStore;

    private static final Set<String> CODE_EXTENSIONS = Set.of(
            ".java", ".py", ".ts", ".tsx", ".js", ".jsx", ".go", ".rs",
            ".sql", ".xml", ".yml", ".yaml", ".json", ".properties"
    );

    @Override
    public String getRepoMap(Long projectId) {
        // TODO: 集成 Tree-sitter 进行完整 AST 解析，构建更精确的类/方法/依赖关系图
        // 当前版本基于文件结构简化返回
        return String.format("[Project %d] Repo structure loaded from vector index", projectId);
    }

    @Override
    public String retrieveRelevantCode(Long projectId, String context) {
        try {
            Embedding queryEmbedding = embeddingService.embed(context);
            List<EmbeddingMatch<TextSegment>> matches =
                    embeddingStore.findRelevant(queryEmbedding, 10);

            return matches.stream()
                    .filter(m -> {
                        String pid = m.embedded().metadata().getString("projectId");
                        return pid != null && pid.equals(String.valueOf(projectId));
                    })
                    .map(m -> "// File: " + m.embedded().metadata().getString("filePath")
                            + "\n" + m.embedded().text())
                    .collect(Collectors.joining("\n\n---\n\n"));
        } catch (Exception e) {
            log.error("代码检索失败, projectId={}", projectId, e);
            throw new BizException(ErrorCode.CODE_PARSE_ERROR, e);
        }
    }

    @Override
    public void indexRepository(Long projectId, String repoPath) {
        try {
            Path root = Paths.get(repoPath);
            List<Path> codeFiles = new ArrayList<>();

            Files.walkFileTree(root, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    String fileName = file.toString();
                    if (CODE_EXTENSIONS.stream().anyMatch(fileName::endsWith)) {
                        codeFiles.add(file);
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                    String dirName = dir.getFileName().toString();
                    if (dirName.equals("node_modules") || dirName.equals(".git")
                            || dirName.equals("target") || dirName.equals("build")) {
                        return FileVisitResult.SKIP_SUBTREE;
                    }
                    return FileVisitResult.CONTINUE;
                }
            });

            for (Path file : codeFiles) {
                String content = Files.readString(file);
                List<String> chunks = splitCodeIntoChunks(content);

                for (String chunk : chunks) {
                    Embedding embedding = embeddingService.embed(chunk);
                    TextSegment segment = TextSegment.from(chunk,
                            Metadata.from("projectId", String.valueOf(projectId))
                                    .put("filePath", root.relativize(file).toString()));
                    embeddingStore.add(embedding, segment);
                }
            }

            log.info("项目代码已索引: projectId={}, files={}", projectId, codeFiles.size());
        } catch (IOException e) {
            log.error("索引代码库失败: projectId={}", projectId, e);
            throw new BizException(ErrorCode.CODE_PARSE_ERROR, e);
        }
    }

    @Override
    public void incrementalIndex(Long projectId, String commitHash) {
        log.info("增量索引: projectId={}, commit={}", projectId, commitHash);
        // TODO: 通过 JGit 获取 diff，只重新索引变更文件
    }

    private List<String> splitCodeIntoChunks(String code) {
        List<String> chunks = new ArrayList<>();
        String[] lines = code.split("\n");
        StringBuilder current = new StringBuilder();
        int lineCount = 0;

        for (String line : lines) {
            current.append(line).append("\n");
            lineCount++;
            if (lineCount >= 50) {
                chunks.add(current.toString());
                current = new StringBuilder();
                lineCount = 0;
            }
        }
        if (!current.isEmpty()) {
            chunks.add(current.toString());
        }
        return chunks;
    }
}
