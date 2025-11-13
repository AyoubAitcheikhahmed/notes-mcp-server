package org.mcp.notes.service;

import java.util.ArrayList;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import org.mcp.notes.model.NoteChunk;
import org.mcp.notes.model.NoteDocument;

@ApplicationScoped
public class NoteChunker {

    private static final int DEFAULT_MAX_CHARS = 1200;
    private static final int DEFAULT_MIN_CHARS = 400;

    public List<NoteChunk> chunk(NoteDocument document) {
        var chunks = new ArrayList<NoteChunk>();

        var currentHeading = document.title();
        var builder = new StringBuilder();
        var index = 0;

        var lines = document.content().split("\r?\n");
        for (var line : lines) {
            var trimmed = line.trim();
            if (isHeading(trimmed)) {
                index = flushChunk(document, chunks, currentHeading, builder, index);
                currentHeading = stripHeading(trimmed);
                continue;
            }

            appendLine(builder, line);

            if (builder.length() >= DEFAULT_MAX_CHARS) {
                index = flushChunk(document, chunks, currentHeading, builder, index);
            }
        }

        flushChunk(document, chunks, currentHeading, builder, index);

        return chunks;
    }

    private int flushChunk(NoteDocument document, List<NoteChunk> chunks, String heading, StringBuilder builder, int index) {
        var text = builder.toString().trim();
        if (!text.isEmpty()) {
            if (!chunks.isEmpty() && text.length() < DEFAULT_MIN_CHARS) {
                // append to previous chunk to avoid tiny fragments
                var last = chunks.remove(chunks.size() - 1);
                var mergedText = last.text() + "\n\n" + text;
                chunks.add(new NoteChunk(last.notePath(), last.noteTitle(), last.heading(), last.index(), mergedText));
            } else {
                chunks.add(new NoteChunk(document.relativePath(), document.title(), heading, index, text));
                index++;
            }
        }

        builder.setLength(0);
        return index;
    }

    private static void appendLine(StringBuilder builder, String line) {
        if (line == null) {
            return;
        }
        if (builder.length() > 0) {
            builder.append('\n');
        }
        builder.append(line.stripTrailing());
    }

    private static boolean isHeading(String line) {
        return !line.isEmpty() && line.startsWith("#");
    }

    private static String stripHeading(String heading) {
        var cleaned = heading;
        while (cleaned.startsWith("#")) {
            cleaned = cleaned.substring(1);
        }
        return cleaned.trim();
    }
}

