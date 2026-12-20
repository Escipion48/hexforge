package io.github.escipion48.hexforge.model;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** A {@code @PrimaryAdapter} built by a kit. */
public record PrimaryAdapterModel(
        String name, String kit, Optional<String> path, List<EndpointModel> endpoints) {

    public PrimaryAdapterModel {
        Objects.requireNonNull(name, "name should not be null");
        Objects.requireNonNull(kit, "kit should not be null");
        Objects.requireNonNull(path, "path should not be null");
        endpoints = List.copyOf(endpoints);
    }

    /**
     * One endpoint.
     *
     * @param path relative to the adapter path, empty string for the base path
     * @param handles name of the command or query (without suffix)
     */
    public record EndpointModel(
            HttpMethod method, String path, String handles, int status, Access access) {}

    /** HTTP method of an endpoint. */
    public enum HttpMethod {
        GET,
        POST,
        PUT,
        PATCH,
        DELETE
    }

    /** Who may call an endpoint (ADR-0006). */
    public enum Access {
        PUBLIC("public"),
        AUTHENTICATED("authenticated"),
        ADMIN("admin"),
        OWNER_OR_ADMIN("owner-or-admin");

        private final String keyword;

        Access(String keyword) {
            this.keyword = keyword;
        }

        public String keyword() {
            return keyword;
        }

        public static Access fromKeyword(String keyword) {
            for (Access access : values()) {
                if (access.keyword.equals(keyword)) {
                    return access;
                }
            }
            throw new IllegalArgumentException("unknown access: " + keyword);
        }
    }
}
