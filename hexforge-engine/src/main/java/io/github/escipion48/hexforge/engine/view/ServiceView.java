package io.github.escipion48.hexforge.engine.view;

import java.util.List;

/**
 * An application service implementing a use case (GENERATED_CODE.md, "Service bodies by crud").
 *
 * @param annotations class annotations, e.g. {@code @Service}
 * @param handlerAnnotation {@code @CommandHandler} for commands, null for queries
 * @param crud lower-case crud keyword, or null for a TDD body
 * @param port injected port type, or null when the body needs none
 * @param readMapping for {@code read}: {@code aggregate}, {@code record} or {@code manual}
 * @param arguments arguments of {@code create}/{@code update}, or of the record for {@code read}
 */
public record ServiceView(
        String packageName,
        ImportList importList,
        List<String> annotations,
        String name,
        String useCase,
        String input,
        String output,
        String handlerAnnotation,
        boolean lombok,
        String crud,
        String aggregate,
        String port,
        String identity,
        String notFound,
        String identityGetter,
        String readMapping,
        String arguments,
        String marker) {

    public ServiceView {
        annotations = List.copyOf(annotations);
    }

    /** Field name of the injected port: {@code UserPort} is {@code userPort}. */
    public String portField() {
        return port == null ? null : Character.toLowerCase(port.charAt(0)) + port.substring(1);
    }

    /** Variable holding the aggregate: {@code User} is {@code user}. */
    public String variable() {
        return Character.toLowerCase(aggregate.charAt(0)) + aggregate.substring(1);
    }

    public boolean returnsVoid() {
        return output.equals("Void");
    }

    public boolean is(String value) {
        return value.equals(crud);
    }

    /** Qualified names to import, read at render time. */
    public List<String> imports() {
        return importList.all();
    }
}
