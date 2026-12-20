package io.github.escipion48.hexforge.writer;

/** How {@link CreateOnlyWriter} treats files that already exist. */
public enum WriteMode {
    /** Write everything, or nothing at all when any target exists. */
    CREATE,
    /** Write only the files that do not exist yet. */
    SKIP_EXISTING,
    /** Write nothing; report what {@link #CREATE} would do. */
    DRY_RUN
}
