@import io.github.escipion48.hexforge.engine.view.ServiceView
@param ServiceView v
package ${v.packageName()};

@for(String i : v.imports())
import ${i};
@endfor

@for(String a : v.annotations())
${a}
@endfor
public class ${v.name()} implements ${v.useCase()} {
@if(v.port() != null)

    private final ${v.port()} ${v.portField()};
@if(!v.lombok())

    public ${v.name()}(${v.port()} ${v.portField()}) {
        this.${v.portField()} = ${v.portField()};
    }
@endif
@endif

@if(v.handlerAnnotation() != null)
    ${v.handlerAnnotation()}
@endif
    @Override
    public ${v.output()} execute(${v.input()} input) {
@if(v.crud() == null)
        throw new UnsupportedOperationException("hexforge: implement with TDD");
@elseif(v.is("create"))
        ${v.aggregate()} ${v.variable()} = ${v.aggregate()}.create(${v.arguments()});
        ${v.portField()}.save(${v.variable()});
        return @if(v.returnsVoid())null@else${v.variable()}.${v.identityGetter()}()@endif;
@elseif(v.is("list"))
        return ${v.portField()}.findAll(input.pageable());
@elseif(v.is("slice"))
        return ${v.portField()}.findSlice(input.pageable());
@elseif(v.is("read") && v.readMapping().equals("aggregate"))
        return ${v.portField()}.findById(input.${v.identity()}())
                .orElseThrow(() -> new ${v.notFound()}(input.${v.identity()}()));
@else
        ${v.aggregate()} ${v.variable()} =
                ${v.portField()}.findById(input.${v.identity()}())
                        .orElseThrow(() -> new ${v.notFound()}(input.${v.identity()}()));
@if(v.is("update"))
        ${v.variable()}.update(${v.arguments()});
        ${v.portField()}.save(${v.variable()});
        return null;
@elseif(v.is("delete"))
        ${v.portField()}.delete(input.${v.identity()}());
        return null;
@elseif(v.readMapping().equals("record"))
        return new ${v.output()}(${v.arguments()});
@else
        // hexforge: map manually ${v.aggregate()} to ${v.output()}
        throw new UnsupportedOperationException("hexforge: map manually");
@endif
@endif
    }
}
