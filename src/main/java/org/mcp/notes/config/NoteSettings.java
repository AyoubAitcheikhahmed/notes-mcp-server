package org.mcp.notes.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class NoteSettings {

    private static final Logger LOGGER = Logger.getLogger(NoteSettings.class);

    private final Path vaultPath;
    @Inject
    public NoteSettings(
            @ConfigProperty(name = "notes.vault.path") String vaultPathProperty) {

        var resolvedVaultPath = normalizeVaultPath(vaultPathProperty);
        if (!Files.isDirectory(resolvedVaultPath)) {
            throw new IllegalStateException("Configured notes.vault.path does not point to a directory: " + resolvedVaultPath);
        }

        this.vaultPath = resolvedVaultPath;
    }

    public Path vaultPath() {
        return vaultPath;
    }

    private static Path normalizeVaultPath(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("notes.vault.path must be configured with an absolute path to the Obsidian vault");
        }
        var path = Paths.get(value).toAbsolutePath().normalize();
        LOGGER.infof("Using Obsidian vault at %s", path);
        return path;
    }
}

