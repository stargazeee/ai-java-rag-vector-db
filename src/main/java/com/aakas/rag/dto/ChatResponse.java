package com.aakash.rag.dto;

import java.util.List;

public record ChatResponse(String answer, List<Source> sources) {}
