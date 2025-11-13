package org.mcp.notes.model;

public record NoteChunk(String notePath,
        String noteTitle,
        String heading,
        int index,
        String text) {
}

