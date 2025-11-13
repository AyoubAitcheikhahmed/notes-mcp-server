package org.mcp.notes.service;

import static java.util.stream.Collectors.toCollection;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;
import org.mcp.notes.config.NoteSettings;
import org.mcp.notes.model.NoteDocument;

@ApplicationScoped
public class VaultScanner {

    private static final Logger LOGGER = Logger.getLogger(VaultScanner.class);

    private final NoteSettings settings;

    @Inject
    public VaultScanner(NoteSettings settings) {
        this.settings = settings;
    }

    public List<NoteDocument> scan() {
        var vaultPath = settings.vaultPath();
        LOGGER.infof("Scanning vault at %s", vaultPath);

        try (var paths = Files.walk(vaultPath)) {
            return paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".md"))
                    .sorted()
                    .map(this::readDocument)
                    .filter(doc -> doc != null && !doc.content().isBlank())
                    .collect(toCollection(ArrayList::new));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to scan vault at " + vaultPath, e);
        }
    }

    private NoteDocument readDocument(Path path) {
        try {
            var content = Files.readString(path, StandardCharsets.UTF_8);
            var relativePath = settings.vaultPath().relativize(path).toString();
            var title = deriveTitle(path, content);
            return new NoteDocument(path, relativePath, title, content);
        } catch (IOException e) {
            LOGGER.warnf(e, "Failed to read note %s", path);
            return null;
        }
    }

    private static String deriveTitle(Path path, String content) {
        return content.lines()
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .filter(line -> line.startsWith("#"))
                .map(VaultScanner::stripHeadingMarker)
                .findFirst()
                .orElseGet(() -> stripExtension(path.getFileName().toString()));
    }

    private static String stripHeadingMarker(String line) {
        var cleaned = line;
        while (cleaned.startsWith("#")) {
            cleaned = cleaned.substring(1);
        }
        return cleaned.trim();
    }

    private static String stripExtension(String filename) {
        var index = filename.lastIndexOf('.');
        if (index > 0) {
            return filename.substring(0, index);
        }
        return filename;
    }
}

