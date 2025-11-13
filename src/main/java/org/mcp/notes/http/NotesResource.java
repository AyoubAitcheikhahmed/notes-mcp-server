package org.mcp.notes.http;

import java.util.List;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import org.mcp.notes.model.NoteSummary;
import org.mcp.notes.service.NoteIndexService;

@Path("/notes")
@Produces(MediaType.APPLICATION_JSON)
public class NotesResource {

    private final NoteIndexService noteIndexService;

    @Inject
    public NotesResource(NoteIndexService noteIndexService) {
        this.noteIndexService = noteIndexService;
    }

    @GET
    public List<NoteSummary> listNotes() {
        return noteIndexService.listNotes();
    }

    @GET
    @Path("/{path: .+}")
    public Response readNote(@PathParam("path") String path) {
        var note = noteIndexService.findNote(path);
        if (note.isEmpty()) {
            return Response.status(Status.NOT_FOUND)
                    .entity(new ErrorResponse("Unknown note path: " + path))
                    .build();
        }
        var document = note.get();
        return Response.ok(new NoteContent(document.relativePath(), document.title(), document.content())).build();
    }

    public record NoteContent(String path, String title, String content) {
    }

    public record ErrorResponse(String message) {
    }
}

