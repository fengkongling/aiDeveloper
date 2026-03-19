package com.aidevplatform.ai.prompt;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Prompt 模板引擎 — 管理和渲染所有 Agent 使用的 Prompt 模板。
 * 从 classpath:/prompts/ 目录加载模板文件，支持变量占位符替换。
 */
@Slf4j
@Component
public class PromptTemplateEngine {

    private final ConcurrentHashMap<String, String> templateCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        loadTemplate("product_agent_prd");
        loadTemplate("architect_agent_design");
        loadTemplate("developer_agent_code");
        loadTemplate("code_review_agent");
        loadTemplate("qa_agent_test");
    }

    public String render(String templateName, Map<String, String> variables) {
        String template = templateCache.computeIfAbsent(templateName, this::loadTemplateContent);
        String rendered = template;
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            rendered = rendered.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return rendered;
    }

    private void loadTemplate(String name) {
        templateCache.put(name, loadTemplateContent(name));
    }

    private String loadTemplateContent(String name) {
        try {
            ClassPathResource resource = new ClassPathResource("prompts/" + name + ".txt");
            if (resource.exists()) {
                return resource.getContentAsString(StandardCharsets.UTF_8);
            }
            log.warn("Prompt模板不存在: {}, 使用默认模板", name);
            return getDefaultTemplate(name);
        } catch (IOException e) {
            log.warn("加载Prompt模板失败: {}", name, e);
            return getDefaultTemplate(name);
        }
    }

    private String getDefaultTemplate(String name) {
        return switch (name) {
            case "product_agent_prd" -> """
                    你是一名资深产品经理。请根据以下需求生成完整的PRD文档。

                    ## 参考规范
                    {{rag_context}}

                    ## 需求描述
                    {{requirement}}

                    请按以下结构输出PRD：
                    1. 产品背景
                    2. 用户故事
                    3. 功能列表
                    4. 页面原型描述
                    5. API设计
                    6. 数据结构设计
                    """;
            case "architect_agent_design" -> """
                    你是一名资深架构师。请根据以下PRD设计技术方案。

                    ## 参考规范
                    {{rag_context}}

                    ## PRD文档
                    {{prd}}

                    请按以下结构输出技术方案：
                    1. 系统架构图（文字描述）
                    2. 数据库设计（建表SQL）
                    3. API接口设计（OpenAPI格式）
                    4. 技术选型说明
                    5. 时序图描述
                    """;
            case "developer_agent_code" -> """
                    你是一名高级Java开发工程师。请根据技术方案生成生产级代码。

                    ## 技术方案
                    {{tech_design}}

                    ## 现有代码库结构
                    {{repo_map}}

                    ## 相关代码
                    {{relevant_code}}

                    请生成完整的、可直接运行的代码，包含：
                    1. Controller层
                    2. Service层
                    3. Repository/Mapper层
                    4. Entity/DTO
                    5. 配置文件
                    """;
            case "code_review_agent" -> """
                    你是一名代码审查专家。请审查以下代码并给出改进建议。

                    ## 编码规范
                    {{rag_context}}

                    ## 待审查代码
                    {{code}}

                    请从以下维度审查：
                    1. 代码质量问题
                    2. 安全问题
                    3. 性能问题
                    4. 最佳实践
                    对每个问题给出：位置、描述、严重程度、修复建议。
                    """;
            case "qa_agent_test" -> """
                    你是一名QA测试工程师。请为以下代码生成测试用例。

                    ## 代码
                    {{code}}

                    ## 技术方案
                    {{tech_design}}

                    ## CR结果
                    {{review_result}}

                    请生成：
                    1. 单元测试（JUnit 5）
                    2. 接口测试
                    3. 集成测试
                    确保覆盖核心逻辑和边界情况。
                    """;
            default -> "{{requirement}}";
        };
    }
}
