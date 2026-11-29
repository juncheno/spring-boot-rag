# demo-rag

一个基于 **Spring AI** 的最小 RAG（检索增强生成）示例。

用户提问 → 在向量库中检索相关文档 → 把检索结果拼进 Prompt → 交给大模型回答。

## 技术栈

- Java 21 / Spring Boot 4.0.7
- Spring AI 2.0.3
- PostgreSQL + [pgvector](https://github.com/pgvector/pgvector)（向量存储）
- 阿里百炼 `text-embedding-v4`（文本向量化，1024 维）
- DeepSeek `deepseek-chat`（对话生成）

两者都通过 **OpenAI 兼容协议**接入，所以可以共用 Spring AI 的 OpenAI 客户端。

## 工作流程

```
question
   │  embedding
   ▼
VectorStore.similaritySearch(topK=4)
   │  命中的文档片段拼成 context
   ▼
SystemMessage(context + 约束) + UserMessage(question)
   │
   ▼
DeepSeek 生成回答
```

## 环境准备

1. **Java 21**、Maven。
2. **PostgreSQL**，并创建数据库 `rag_demo`，安装 pgvector 扩展：
   ```sql
   CREATE DATABASE rag_demo;
   \c rag_demo
   CREATE EXTENSION IF NOT EXISTS vector;
   ```
3. 两个 API Key：
   - 阿里百炼（DashScope）的 embedding key
   - DeepSeek 的 chat key

## 配置

`src/main/resources/application.properties` 中数据库等配置可直接修改；密钥**不要写进该文件**（它会被提交）。在**项目根目录**新建 `application-local.properties`（已被 `.gitignore` 忽略）：

```properties
deepseek.api-key=sk-你的deepseek-key
dashscope.api-key=sk-你的百炼-key
```

或者不建文件，改成设置环境变量：

```bash
export DEEPSEEK_API_KEY=sk-...
export DASHSCOPE_API_KEY=sk-...
```

> 注意：JDBC URL 使用 `localhost` 而不是 `127.0.0.1`。若本机开着 Clash 等 SOCKS 代理，pgjdbc 会走代理导致连接失败，用 `localhost` 可绕过。

## 运行

```bash
mvn spring-boot:run
```

启动时会初始化 `vector_store` 表（HNSW + COSINE，1024 维）。
如需写入示例文档，启用 `DocumentLoader`（默认关闭，见类上的 `@Component` / `@ConditionalOnProperty`），或将 `rag.vectorstore.enabled` 设为 `true`。

## 调用示例

```bash
curl --get "http://localhost:8080/rag/ask" \
  --data-urlencode "question=StarlightDB 的查询引擎叫什么？"
```

返回：

```json
{
  "answer": "StarlightDB 的查询引擎叫 'Quantum-Leap'。",
  "sources": [
    "The core of StarlightDB is its 'Quantum-Leap' query engine, ..."
  ]
}
```

## 目录结构

```
src/main/java/com/example/demo_rag
├── config/AiConfig.java        # EmbeddingModel / ChatModel / PgVectorStore 装配
└── rag
    ├── RagController.java      # GET /rag/ask
    ├── RagService.java         # 检索 + 拼 Prompt + 调模型
    ├── RagAnswer.java          # 返回结构(answer, sources)
    ├── DocumentLoader.java     # 示例文档写入向量库
    └── StartupChecks.java      # 分步自检(DB / embedding / chat 开关)
```
