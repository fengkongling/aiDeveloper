# AI Dev Platform - AI 自动化研发平台

企业级 AI Software Factory，集成 **Agent 编排 + DevOps + 代码智能 + RAG 知识库**，
实现从需求到部署的全链路自动化研发。

## 架构概览

```
用户层 → 产品平台层(API) → Agent编排层 → AI能力层 → 基础设施层
```

### 核心流程

```
业务需求 → PRD生成 → 技术方案 → 代码生成 → Code Review → 自动测试 → 自动部署
```

### 6大 Agent

| Agent | 职责 |
|-------|------|
| Product Agent | 需求分析，生成PRD文档 |
| Architect Agent | 技术方案设计（架构、DB、API） |
| Developer Agent | 代码自动生成 |
| CodeReview Agent | 代码质量/安全/性能审查 |
| QA Agent | 自动生成单元测试/接口测试/集成测试 |
| DevOps Agent | Git提交 → PR → CI/CD → K8s部署 |

## 技术栈

| 层次 | 技术 |
|------|------|
| 后端框架 | Java 21 + Spring Boot 3.2 |
| Agent编排 | 自研 Orchestrator + Spring State Machine |
| LLM接入 | LangChain4j（支持 OpenAI / Claude / DeepSeek） |
| 向量数据库 | Milvus 2.4 |
| 关系数据库 | PostgreSQL 16 + MyBatis-Plus |
| 缓存 | Redis 7 |
| 消息队列 | RabbitMQ |
| Git操作 | JGit |
| K8s操作 | Fabric8 Kubernetes Client |
| API文档 | SpringDoc OpenAPI (Swagger) |

## 项目模块

```
ai-dev-platform/
├── ai-platform-common        # 通用工具、枚举、异常、DTO
├── ai-platform-domain         # 领域模型、实体、Repository
├── ai-platform-infrastructure # 基础设施（DB、Redis、MQ配置）
├── ai-platform-ai             # AI能力层（LLM、RAG、代码智能、Prompt引擎）
├── ai-platform-agent          # Agent编排层（6大Agent + Orchestrator + 状态机）
├── ai-platform-devops         # DevOps集成（Git、CI/CD、K8s）
└── ai-platform-api            # REST API层（10+控制器、Swagger文档）
```

## 快速开始

### 1. 启动基础设施

```bash
docker-compose up -d
```

### 2. 配置AI密钥

```bash
export AI_API_KEY=sk-your-api-key
export AI_BASE_URL=https://api.openai.com/v1
export AI_MODEL=gpt-4o
```

### 3. 编译运行

```bash
cd ai-dev-platform
mvn clean package -DskipTests
java -jar ai-platform-api/target/ai-platform-api-1.0.0-SNAPSHOT.jar
```

### 4. 访问

- API文档: http://localhost:8080/swagger-ui.html
- 健康检查: http://localhost:8080/actuator/health

## API 接口概览

| 模块 | 路径 | 说明 |
|------|------|------|
| 项目管理 | `/api/v1/projects` | 项目创建、列表、代码库索引 |
| 需求管理 | `/api/v1/requirements` | 需求输入（页面1） |
| PRD生成 | `/api/v1/prd` | PRD自动生成（页面2） |
| 技术方案 | `/api/v1/tech-design` | 技术方案设计（页面3） |
| 代码生成 | `/api/v1/code-generation` | AI自动开发（页面4） |
| 代码审查 | `/api/v1/code-review` | Code Review（页面5） |
| 自动测试 | `/api/v1/tests` | 测试用例生成（页面6） |
| CI/CD | `/api/v1/cicd` | 构建部署（页面7） |
| Agent监控 | `/api/v1/monitor` | 运行状态与日志（页面8） |
| 流水线 | `/api/v1/pipeline` | 一键启动完整流水线 |
| 知识库 | `/api/v1/knowledge` | RAG知识文档管理 |

## 设计亮点

1. **策略模式 Agent 体系** — 每个 Agent 实现统一 `Agent` 接口，通过 `AgentRegistry` 自动注册
2. **模板方法执行流程** — `AbstractAgent` 封装校验→执行→后置处理→异常处理的统一模板
3. **状态机流水线** — Spring State Machine 保证阶段合法流转
4. **异步编排器** — `PipelineOrchestrator` 支持全流程执行、断点续跑、单步调试
5. **多模型切换** — 通过 LangChain4j 配置即可切换 OpenAI/Claude/DeepSeek
6. **RAG知识增强** — Agent 执行前自动检索企业规范，输出更符合公司标准
7. **代码智能引擎** — 向量化代码库，AI 基于已有代码生成兼容的新代码
8. **全链路可观测** — 每个 Agent 任务都有独立记录，支持日志追踪
