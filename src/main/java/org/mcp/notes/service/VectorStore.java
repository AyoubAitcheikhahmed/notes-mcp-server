package org.mcp.notes.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.mcp.notes.model.NoteChunk;

@ApplicationScoped
public class VectorStore {

    private final EmbeddingService embeddingService;
    private volatile List<ChunkEmbedding> embeddings = List.of();

    @Inject
    public VectorStore(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    public void rebuild(List<NoteChunk> chunks) {
        var items = new ArrayList<ChunkEmbedding>(chunks.size());
        for (var chunk : chunks) {
            var vector = embeddingService.embed(chunk.text());
            items.add(new ChunkEmbedding(chunk, vector, l2Norm(vector)));
        }
        this.embeddings = List.copyOf(items);
    }

    public List<Match> search(double[] queryVector, int topK) {
        var queryNorm = l2Norm(queryVector);
        if (queryNorm == 0.0) {
            return List.of();
        }

        var matches = new ArrayList<Match>();

        for (var embedding : embeddings) {
            if (embedding.norm <= 0.0) {
                continue;
            }

            var similarity = dotProduct(queryVector, embedding.vector) / (queryNorm * embedding.norm);
            if (!Double.isNaN(similarity) && similarity > 0.0) {
                matches.add(new Match(embedding.chunk, similarity));
            }
        }

        matches.sort(Comparator.comparingDouble(Match::score).reversed());

        if (matches.size() > topK) {
            return List.copyOf(matches.subList(0, topK));
        }

        return List.copyOf(matches);
    }

    public int size() {
        return embeddings.size();
    }

    private static double dotProduct(double[] a, double[] b) {
        var length = Math.min(a.length, b.length);
        var sum = 0.0;
        for (var i = 0; i < length; i++) {
            sum += a[i] * b[i];
        }
        return sum;
    }

    private static double l2Norm(double[] vector) {
        var sum = 0.0;
        for (var value : vector) {
            sum += value * value;
        }
        return Math.sqrt(sum);
    }

    private record ChunkEmbedding(NoteChunk chunk, double[] vector, double norm) {
    }

    public record Match(NoteChunk chunk, double score) {
    }
}

