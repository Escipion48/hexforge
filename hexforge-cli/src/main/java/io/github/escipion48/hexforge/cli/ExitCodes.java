package io.github.escipion48.hexforge.cli;

/** Process exit codes of every command (docs/ARCHITECTURE.md, "CLI"). */
final class ExitCodes {

    static final int OK = 0;
    static final int VALIDATION_ERRORS = 1;
    static final int WRITE_CONFLICTS = 2;
    static final int INTERNAL_ERROR = 3;

    private ExitCodes() {}
}
