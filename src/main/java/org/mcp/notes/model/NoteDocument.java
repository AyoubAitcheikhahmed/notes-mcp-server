package org.mcp.notes.model;

import java.nio.file.Path;

public record NoteDocument(Path absolutePath, String relativePath, String title, String content) {
}

