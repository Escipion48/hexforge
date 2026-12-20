package io.github.escipion48.hexforge.engine.view;

import java.util.List;

/**
 * A use case interface: {@code interface XUseCase extends UseCase<XCommand, R>}.
 *
 * @param exceptions simple names of the exceptions it documents
 */
public record UseCaseView(
        String packageName,
        ImportList importList,
        String name,
        String useCase,
        String input,
        String output,
        List<String> exceptions) {

    public UseCaseView {
        exceptions = List.copyOf(exceptions);
    }

    /** Qualified names to import, read at render time. */
    public List<String> imports() {
        return importList.all();
    }
}
