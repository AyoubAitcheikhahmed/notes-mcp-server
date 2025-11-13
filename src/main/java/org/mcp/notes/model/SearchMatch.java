package org.mcp.notes.model;

public record SearchMatch(String path,
        String title,
        String heading,
        String snippet,
        double score) {
}

