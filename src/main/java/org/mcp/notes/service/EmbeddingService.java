package org.mcp.notes.service;

import java.util.Locale;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EmbeddingService {

    private static final int VECTOR_SIZE = 256;

    public double[] embed(String text) {
        var vector = new double[VECTOR_SIZE];
        if (text == null || text.isBlank()) {
            return vector;
        }

        var tokens = text.toLowerCase(Locale.ROOT).split("\\s+");
        for (var token : tokens) {
            if (token.isBlank()) {
                continue;
            }
            var bucket = Math.floorMod(token.hashCode(), VECTOR_SIZE);
            vector[bucket] += 1.0;
        }

        // Term frequency normalization
        var tokenCount = tokens.length;
        if (tokenCount > 0) {
            for (var i = 0; i < vector.length; i++) {
                vector[i] /= tokenCount;
            }
        }

        return vector;
    }
}

