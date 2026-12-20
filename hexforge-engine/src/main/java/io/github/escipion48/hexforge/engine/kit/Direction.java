package io.github.escipion48.hexforge.engine.kit;

/** Which side of the hexagon a kit builds. */
public enum Direction {
    /** Primary adapters: drive the application ({@code primaryAdapter}). */
    IN,
    /** Secondary adapters: implement a secondary port ({@code secondaryPort}). */
    OUT
}
