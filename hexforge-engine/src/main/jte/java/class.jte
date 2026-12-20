@import io.github.escipion48.hexforge.engine.view.ClassView
@import io.github.escipion48.hexforge.engine.view.FieldView
@import io.github.escipion48.hexforge.engine.view.MethodView
@param ClassView v
package ${v.packageName()};

@for(String i : v.imports())
import ${i};
@endfor

@for(String a : v.annotations())
${a}
@endfor
public class ${v.name()} {
@for(FieldView f : v.patternFields())

    private static final Pattern ${f.patternConstant()} = Pattern.compile(${f.patternLiteral()});
@endfor

    ${v.identityAnnotation()} private final ${v.identity().type()} ${v.identity().name()};
@if(v.versioned())
    private final Long version;
@endif
@for(FieldView f : v.fields())
    private ${f.type()} ${f.name()};
@endfor

    private ${v.name()}(${v.constructorParameters()}) {
        @template.java.checks(fields = v.stateFields())
        this.${v.identity().name()} = ${v.identity().name()};
@if(v.versioned())
        this.version = version;
@endif
        @template.java.assign(fields = v.fields())
    }

    /** Creates a new ${v.name()}. */
    public static ${v.name()} create(${v.createParameters()}) {
        return new ${v.name()}(${v.createArguments()});
    }

    /** Rebuilds a ${v.name()} from storage. */
    public static ${v.name()} reconstitute(${v.constructorParameters()}) {
        return new ${v.name()}(${v.constructorArguments()});
    }
@if(!v.updateFields().isEmpty())

    /** Replaces the given fields, with the same checks as on creation. */
    public void update(${v.updateParameters()}) {
        @template.java.checks(fields = v.updateFields())
        @template.java.assign(fields = v.updateFields())
    }
@endif
@for(FieldView f : v.explicitGetters())

    public ${f.type()} ${f.getter()}() {
@if(f.mutableCopy() != null)
        return @if(f.nullable())${f.name()} == null ? null : @endif${f.copy()}(${f.name()});
@else
        return ${f.name()};
@endif
    }
@endfor
@if(v.versioned() && !v.lombok())

    public Long getVersion() {
        return version;
    }
@endif
@for(MethodView m : v.behaviors())

    ${m.signature()} {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }
@endfor
}
