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
2. Set your OpenAI key (env var or `src/main/resources/application.yml`).
3. `mvn spring-boot:run`
4. `POST /api/rag/ingest` with documents.
5. `POST /api/rag/chat` with a question.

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
