package org.mcp.notes.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;
import org.mcp.notes.model.NoteDocument;
import org.mcp.notes.model.NoteSummary;

import io.quarkus.runtime.Startup;

@ApplicationScoped
@Startup
public class NoteIndexService {

    private static final Logger LOGGER = Logger.getLogger(NoteIndexService.class);

    private final VaultScanner vaultScanner;
    private volatile List<NoteDocument> documents = List.of();
    private volatile Map<String, NoteDocument> documentsByPath = Map.of();

    @Inject
    public NoteIndexService(VaultScanner vaultScanner) {
        this.vaultScanner = vaultScanner;
    }

    @PostConstruct
    void initialise() {
        refreshIndex();
    }

    public synchronized void refreshIndex() {
        var scannedDocuments = vaultScanner.scan();
        var byPath = new HashMap<String, NoteDocument>();
        for (var document : scannedDocuments) {
            byPath.put(document.relativePath(), document);
        }

        documents = List.copyOf(scannedDocuments);
        documentsByPath = Map.copyOf(byPath);
        LOGGER.infof("Indexed %d notes", documents.size());
    }

    public List<NoteSummary> listNotes() {
        return documents.stream()
                .map(document -> new NoteSummary(document.title(), document.relativePath()))
                .sorted((a, b) -> a.title().compareToIgnoreCase(b.title()))
                .collect(Collectors.toList());
    }

    public Optional<NoteDocument> findNote(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(documentsByPath.get(relativePath));
    }
}

