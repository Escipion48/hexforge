@import io.github.escipion48.hexforge.engine.view.SimpleTypeView
@param SimpleTypeView v
package ${v.packageName()};

@for(String i : v.imports())
import ${i};
@endfor

@for(String a : v.annotations())
${a}
@endfor
public enum ${v.name()} {
    ${String.join(",\n    ", v.values())}
}
