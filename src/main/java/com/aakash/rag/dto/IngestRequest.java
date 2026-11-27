package com.aakash.rag.dto;

import java.util.List;

public record IngestRequest(List<Chunk> documents) {

    public record Chunk(String id, String content) {}
}
