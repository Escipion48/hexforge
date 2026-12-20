package com.example.app.notes.domain;

import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
public class Comment {
    @Identity private final UUID id;
    private UUID authorId;
    private String text;
    private Instant createdAt;

    private Comment(UUID id, UUID authorId, String text, Instant createdAt) {
        Objects.requireNonNull(id, "id should not be null");
        Objects.requireNonNull(authorId, "authorId should not be null");
        Objects.requireNonNull(text, "text should not be null");
        Objects.requireNonNull(createdAt, "createdAt should not be null");
        if (text.isBlank()) {
            throw new IllegalArgumentException("text should not be blank");
        }
        if (text.length() < 1 || text.length() > 2000) {
            throw new IllegalArgumentException("text size should be between 1 and 2000");
        }

        this.id = id;
        this.authorId = authorId;
        this.text = text;
        this.createdAt = createdAt;
    }

    /** Creates a new Comment. */
    public static Comment create(UUID authorId, String text, Instant createdAt) {
        return new Comment(UUID.randomUUID(), authorId, text, createdAt);
    }

    /** Rebuilds a Comment from storage. */
    public static Comment reconstitute(UUID id, UUID authorId, String text, Instant createdAt) {
        return new Comment(id, authorId, text, createdAt);
    }

    public UUID getId() {
        return id;
    }

    public UUID getAuthorId() {
        return authorId;
    }

    public String getText() {
        return text;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
