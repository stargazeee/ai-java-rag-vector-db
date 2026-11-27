# RAG Application using Java + Vector Database

Retrieval-Augmented Generation (RAG) backend built with **Java + Spring Boot** and **Spring AI**, persisting document embeddings in **Qdrant** (vector database) and generating grounded answers via OpenAI.

## Overview

- **Ingest**: client posts documents → Spring AI `VectorStore` embeds them → upserts into Qdrant collection.
- **Query**: client posts a question → question is embedded → similarity search in Qdrant → top-K chunks retrieved → context injected into prompt → OpenAI chat generates the answer → sources returned.

## Tech Stack

- Java 21, Spring Boot 4.x, Spring AI 2.1.0
- Spring AI + OpenAI (chat + text embeddings)
- Spring AI + Qdrant (vector store, gRPC)
- Maven

## Prerequisites

- JDK 21+
- Maven 3.9+
- OpenAI API key (`OPENAI_API_KEY`)
- Qdrant running (Docker or local binary; gRPC port 6334)

## Run

1. Start Qdrant.
2. Set your OpenAI key (`OPENAI_API_KEY`).
3. `mvn spring-boot:run`
4. Health check: `GET /actuator/health`
5. `POST /api/rag/ingest` with documents.
6. `POST /api/rag/chat` with a question.

## Demo

```bash
curl -X POST http://localhost:8080/api/rag/ingest \
  -H "Content-Type: application/json" \
  -d '{"documents":[{"id":"refund-1","content":"The refund policy allows returns within 30 days."}]}'

curl -X POST http://localhost:8080/api/rag/chat \
  -H "Content-Type: application/json" \
  -d '{"question":"What is the refund policy?","topK":5}'
```

## Logs & Alerts

- Logback console + file appenders (`logs/rag-app.log`, rolling daily).
- Structured-ish pattern: timestamp, thread, level, logger, message.
- Ingest/chat events logged at INFO; retrieval miss logged at WARN.

## API

### `POST /api/rag/ingest`

```json
{
  "documents": [
    { "id": "chunk-1", "content": "The refund policy allows returns within 30 days." }
  ]
}
```

Response: `{ "addedCount": 1 }`

### `POST /api/rag/demo`

One-click demo: ingests sample documents into the vector store.

Response: `{ "addedCount": 3 }`

### `POST /api/rag/chat`

```json
{ "question": "What is the refund policy?", "topK": 5 }
```

Response:

```json
{
  "answer": "The refund policy allows returns within 30 days.",
  "sources": [{ "content": "The refund policy allows returns within 30 days.", "score": 0.92 }]
}
```

## Roadmap

- [ ] Chunking + embedding pipeline for raw documents
- [ ] Metadata filtering in Qdrant search
- [ ] Streaming chat responses
- [ ] Evaluation of retrieval quality

## License

MIT
