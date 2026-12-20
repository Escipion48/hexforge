@import io.github.escipion48.hexforge.engine.view.PortView
@param PortView v
package ${v.packageName()};

@for(String i : v.imports())
import ${i};
@endfor

@for(String a : v.annotations())
${a}
@endfor
public interface ${v.name()} extends ${String.join(", ", v.supertypes())} {
@for(String finder : v.finders())

    ${finder};
@endfor
}
