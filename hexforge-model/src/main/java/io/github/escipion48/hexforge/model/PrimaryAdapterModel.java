package io.github.escipion48.hexforge.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * A {@code @PrimaryAdapter} built by a kit.
 *
 * @param errors rest kit: HTTP status by exception class name, in declaration order
 * @param requests rest kit: custom request bodies
 * @param responses rest kit: custom responses
 */
public record PrimaryAdapterModel(
        String name,
        String kit,
        Optional<String> path,
        List<EndpointModel> endpoints,
        Map<String, Integer> errors,
        List<CustomRecordModel> requests,
        List<CustomRecordModel> responses,
        SourceLocation at)
        implements AdapterModel {

    public PrimaryAdapterModel {
        Objects.requireNonNull(name, "name should not be null");
        Objects.requireNonNull(kit, "kit should not be null");
        Objects.requireNonNull(path, "path should not be null");
        endpoints = List.copyOf(endpoints);
        errors = Collections.unmodifiableMap(new LinkedHashMap<>(errors));
        requests = List.copyOf(requests);
        responses = List.copyOf(responses);
        Objects.requireNonNull(at, "at should not be null");
    }

    @Override
    public Optional<String> kitId() {
        return Optional.of(kit);
    }

    /**
     * One endpoint.
     *
     * @param path relative to the adapter path, empty string for the base path
     * @param handles name of the command or query (without suffix)
     */
    public record EndpointModel(
            HttpMethod method,
            String path,
            String handles,
            int status,
            Access access,
            SourceLocation at) {}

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
