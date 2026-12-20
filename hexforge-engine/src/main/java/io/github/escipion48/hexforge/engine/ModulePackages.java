package io.github.escipion48.hexforge.engine;

import java.util.Objects;

/** Packages and source paths of one module, following the hexagonal layout (ADR-0008). */
public record ModulePackages(String basePackage, String module) {

    public ModulePackages {
        Objects.requireNonNull(basePackage, "basePackage should not be null");
        Objects.requireNonNull(module, "module should not be null");
    }

    public String root() {
        return basePackage + "." + module;
    }

    public String domain() {
        return root() + ".domain";
    }

    public String domainEvent() {
        return domain() + ".event";
    }

    public String portIn() {
        return root() + ".application.port.in";
    }

    public String command() {
        return portIn() + ".command";
    }

    public String query() {
        return portIn() + ".query";
    }

    public String portOut() {
        return root() + ".application.port.out";
    }

    public String service() {
        return root() + ".application.service";
    }

    /** The project's shared types written by {@code init}. */
    public String common() {
        return basePackage + ".common";
    }

    /** {@code src/main/java/<package as path>/<file>}. */
    public static String sourcePath(String packageName, String fileName) {
        return "src/main/java/" + packageName.replace('.', '/') + "/" + fileName;
    }
}
