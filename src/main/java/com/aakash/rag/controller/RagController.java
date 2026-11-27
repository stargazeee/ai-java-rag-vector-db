package com.aakash.rag.controller;

import com.aakash.rag.dto.ChatRequest;
import com.aakash.rag.dto.ChatResponse;
import com.aakash.rag.dto.IngestRequest;
import com.aakash.rag.dto.IngestResponse;
import com.aakash.rag.service.RagService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/api/rag/ingest")
    public IngestResponse ingest(@RequestBody IngestRequest request) {
        return ragService.ingest(request);
    }

    @PostMapping("/api/rag/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return ragService.chat(request);
    }

    @PostMapping("/api/rag/demo")
    public IngestResponse demo() {
        IngestRequest request = new IngestRequest(List.of(
                new IngestRequest.Chunk("refund-policy", "The refund policy allows returns within 30 days of purchase."),
                new IngestRequest.Chunk("cancellation", "Cancellations must be requested before the ride starts."),
                new IngestRequest.Chunk("support", "For support contact support@rideflow.example.")
        ));
        return ragService.ingest(request);
    }
}
