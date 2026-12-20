package io.github.escipion48.hexforge.engine;

import io.github.escipion48.hexforge.engine.view.MethodView;
import io.github.escipion48.hexforge.model.MethodModel;
import java.util.List;

/** Builds {@link MethodView}s from behaviours and domain service methods. */
public final class Methods {

    private Methods() {}

    public static MethodView view(MethodModel method, Imports imports) {
        String returnType = method.returnType().map(imports::type).orElse("void");
        List<String> parameters =
                method.parameters().stream()
                        .map(p -> imports.type(p.type(), p.nullable()) + " " + p.name())
                        .toList();
        return new MethodView(
                "public "
                        + (method.isStatic() ? "static " : "")
                        + returnType
                        + " "
                        + method.name()
                        + "("
                        + String.join(", ", parameters)
                        + ")");
    }
}
