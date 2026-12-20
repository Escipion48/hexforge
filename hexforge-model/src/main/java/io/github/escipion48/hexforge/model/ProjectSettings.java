package io.github.escipion48.hexforge.model;

import java.util.Objects;
import java.util.Optional;

/**
 * Project-wide settings read from {@code .hexforge/project.yaml}.
 *
 * @param basePackage root package of the application, e.g. {@code com.example.app}
 * @param javaVersion Java release of the generated project
 * @param securityPrincipal fully qualified type injected as {@code requester}, if the project uses
 *     ownership rules
 * @param lombok generated classes use Lombok for getters and constructors (ADR-0010)
 */
public record ProjectSettings(
        String basePackage, int javaVersion, Optional<String> securityPrincipal, boolean lombok) {

    public static final int DEFAULT_JAVA_VERSION = 27;

    public ProjectSettings {
        Objects.requireNonNull(basePackage, "basePackage should not be null");
        Objects.requireNonNull(securityPrincipal, "securityPrincipal should not be null");
    }
}
