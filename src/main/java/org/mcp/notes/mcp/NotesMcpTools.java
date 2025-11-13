package org.mcp.notes.mcp;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.mcp.notes.model.NoteSummary;
import org.mcp.notes.service.NoteIndexService;

import io.quarkiverse.mcp.server.McpServer;
import io.quarkiverse.mcp.server.Tool;
import io.quarkiverse.mcp.server.ToolArg;
import io.quarkiverse.mcp.server.ToolResponse;

@ApplicationScoped
@McpServer(McpServer.DEFAULT)
public class NotesMcpTools {

    private final NoteIndexService noteIndexService;

    @Inject
    public NotesMcpTools(NoteIndexService noteIndexService) {
        this.noteIndexService = noteIndexService;
    }

    @Tool(name = "list_notes", title = "List notes", description = "Return titles and paths for indexed notes.", structuredContent = true)
    public ToolResponse listNotes() {
        var notes = noteIndexService.listNotes();
        return ToolResponse.structuredSuccess(new ListNotesResponse(notes));
    }

    @Tool(name = "read_note", title = "Read note", description = "Load the full markdown content for a note.", structuredContent = true)
    public ToolResponse readNote(@ToolArg(description = "Relative path of the note inside the vault") String path) {
        var note = noteIndexService.findNote(path);
        if (note.isEmpty()) {
            return ToolResponse.error("Unknown note path: " + path);
        }
        var document = note.get();
        return ToolResponse.structuredSuccess(new ReadNoteResponse(document.relativePath(), document.title(), document.content()));
    }

    public record ListNotesResponse(List<NoteSummary> notes) {
    }

    public record ReadNoteResponse(String path, String title, String content) {
    }
}

