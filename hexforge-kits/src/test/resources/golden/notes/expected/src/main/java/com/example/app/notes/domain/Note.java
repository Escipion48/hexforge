package com.example.app.notes.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@AggregateRoot
public class Note {
    @Identity private final UUID id;
    private final Long version;
    private UUID ownerId;
    private String title;
    private String body;
    private boolean pinned;
    private Set<String> tags;
    private List<Comment> comments;

    private Note(
            UUID id,
            Long version,
            UUID ownerId,
            String title,
            String body,
            boolean pinned,
            Set<String> tags,
            List<Comment> comments) {
        Objects.requireNonNull(id, "id should not be null");
        Objects.requireNonNull(ownerId, "ownerId should not be null");
        Objects.requireNonNull(title, "title should not be null");
        Objects.requireNonNull(body, "body should not be null");
        Objects.requireNonNull(tags, "tags should not be null");
        Objects.requireNonNull(comments, "comments should not be null");
        if (title.isBlank()) {
            throw new IllegalArgumentException("title should not be blank");
        }
        if (title.length() > 200) {
            throw new IllegalArgumentException("title size should be at most 200");
        }

        this.id = id;
        this.version = version;
        this.ownerId = ownerId;
        this.title = title;
        this.body = body;
        this.pinned = pinned;
        this.tags = new LinkedHashSet<>(tags);
        this.comments = new ArrayList<>(comments);
    }

    /** Creates a new Note. */
    public static Note create(
            UUID ownerId,
            String title,
            String body,
            boolean pinned,
            Set<String> tags,
            List<Comment> comments) {
        return new Note(UUID.randomUUID(), null, ownerId, title, body, pinned, tags, comments);
    }

    /** Rebuilds a Note from storage. */
    public static Note reconstitute(
            UUID id,
            Long version,
            UUID ownerId,
            String title,
            String body,
            boolean pinned,
            Set<String> tags,
            List<Comment> comments) {
        return new Note(id, version, ownerId, title, body, pinned, tags, comments);
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public boolean isPinned() {
        return pinned;
    }

    public Set<String> getTags() {
        return Set.copyOf(tags);
    }

    public List<Comment> getComments() {
        return List.copyOf(comments);
    }

    public Long getVersion() {
        return version;
    }

    public void rename(String title) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }

    public void pin() {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }

    public void unpin() {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }

    public Comment addComment(UUID authorId, String text) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }

    public boolean isOwnedBy(UUID userId) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }
}
