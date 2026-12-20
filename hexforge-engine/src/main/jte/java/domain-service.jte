@import io.github.escipion48.hexforge.engine.view.DomainServiceView
@import io.github.escipion48.hexforge.engine.view.MethodView
@param DomainServiceView v
package ${v.packageName()};

@for(String i : v.imports())
import ${i};
@endfor

@for(String a : v.annotations())
${a}
@endfor
public @if(v.utility())final @endifclass ${v.name()} {
@if(v.utility())

    private ${v.name()}() {}
@endif
@for(MethodView m : v.methods())

    ${m.signature()} {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }
@endfor
}
