package com.aakash.rag.service;

import com.aakash.rag.dto.ChatRequest;
import com.aakash.rag.dto.ChatResponse;
import com.aakash.rag.dto.IngestRequest;
import com.aakash.rag.dto.Source;
import org.springframework.ai.chat.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.document.EmbeddedDocument;
import org.springframework.ai.document.ScoredDocument;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RagService {

    private static final Logger log = LoggerFactory.getLogger(RagService.class);

    private final VectorStore vectorStore;
    private final ChatModel chatModel;

    public RagService(VectorStore vectorStore, ChatModel chatModel) {
        this.vectorStore = vectorStore;
        this.chatModel = chatModel;
    }

    public IngestResponse ingest(IngestRequest request) {
        List<EmbeddedDocument> documents = request.documents().stream()
                .map(chunk -> EmbeddedDocument.builder()
                        .id(chunk.id())
                        .content(chunk.content())
                        .build())
                .toList();

        try {
            vectorStore.add(documents);
            log.info("Ingested {} document(s) into vector store", documents.size());
        } catch (Exception e) {
            log.error("Failed to ingest documents into vector store", e);
            throw e;
        }

        return new IngestResponse(documents.size());
    }

    public ChatResponse chat(ChatRequest request) {
        List<ScoredDocument> results;
        try {
            results = vectorStore.similaritySearch(
                    SearchRequest.builder().query(request.question()).topK(request.topK()).build());
        } catch (Exception e) {
            log.error("Similarity search failed for question: {}", request.question(), e);
            throw e;
        }

        String context = results.stream()
                .map(doc -> doc.getContent())
                .collect(Collectors.joining("\n\n"));

        if (results.isEmpty()) {
            log.warn("No relevant context found for question: {}", request.question());
        }

        String answer;
        try {
            answer = chatModel.call(new Prompt(
                            "You are a helpful assistant. Answer the question using ONLY the provided context.\n\n"
                                    + "Context:\n" + context + "\n\nQuestion: " + request.question()))
                    .getResult()
                    .getOutput()
                    .getContent();
        } catch (Exception e) {
            log.error("Failed to generate answer for question: {}", request.question(), e);
            throw e;
        }

        double topScore = results.stream().mapToDouble(doc -> doc.getScore()).max().orElse(0.0);
        log.info("Answered question with topK={} sources (top score: {})",
                request.topK(), topScore);

        List<Source> sources = results.stream()
                .map(doc -> new Source(doc.getContent(), doc.getScore()))
                .toList();

        return new ChatResponse(answer, sources);
    }
}
