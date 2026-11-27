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

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RagService {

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

        vectorStore.add(documents);

        return new IngestResponse(documents.size());
    }

    public ChatResponse chat(ChatRequest request) {
        List<ScoredDocument> results = vectorStore.similaritySearch(
                SearchRequest.builder().query(request.question()).topK(request.topK()).build());

        String context = results.stream()
                .map(doc -> doc.getContent())
                .collect(Collectors.joining("\n\n"));

        String answer = chatModel.call(new Prompt(
                        "You are a helpful assistant. Answer the question using ONLY the provided context.\n\n"
                                + "Context:\n" + context + "\n\nQuestion: " + request.question()))
                .getResult()
                .getOutput()
                .getContent();

        List<Source> sources = results.stream()
                .map(doc -> new Source(doc.getContent(), doc.getScore()))
                .toList();

        return new ChatResponse(answer, sources);
    }
}
