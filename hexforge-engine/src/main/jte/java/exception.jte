@import io.github.escipion48.hexforge.engine.view.SimpleTypeView
@param SimpleTypeView v
package ${v.packageName()};

@for(String i : v.imports())
import ${i};
@endfor

/** ${v.text()} */
public class ${v.name()} extends RuntimeException {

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
