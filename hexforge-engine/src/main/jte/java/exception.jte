@import io.github.escipion48.hexforge.engine.view.SimpleTypeView
@param SimpleTypeView v
package ${v.packageName()};

import java.io.Serial;
@for(String i : v.imports())
import ${i};
@endfor

/** ${v.text()} */
public class ${v.name()} extends RuntimeException {

    @Serial private static final long serialVersionUID = 1L;

@if(v.values().isEmpty())
    public ${v.name()}(String message) {
        super(message);
    }
@else
    public ${v.name()}(${v.values().getFirst()} id) {
        super("${v.name().replace("NotFoundException", "")} " + id + " not found");
    }
@endif
}
