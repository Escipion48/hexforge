@import io.github.escipion48.hexforge.engine.view.RecordView
@import io.github.escipion48.hexforge.engine.view.FieldView
@import gg.jte.support.ForSupport
@param RecordView v
package ${v.packageName()};

@for(String i : v.imports())
import ${i};
@endfor

@if(v.javadoc() != null)
/** ${v.javadoc()} */
@endif
@for(String a : v.annotations())
${a}
@endfor
public record ${v.name()}(${v.components()}) {
@for(FieldView f : v.patternFields())

    private static final Pattern ${f.patternConstant()} = Pattern.compile(${f.patternLiteral()});
@endfor
@if(v.hasCompactConstructor())

    public ${v.name()} {
        @template.java.checks(fields = v.fields())
@for(FieldView f : v.fields())
@if(f.copy() != null)
        ${f.name()} = @if(f.nullable())${f.name()} == null ? null : @endif${f.copy()}(${f.name()});
@endif
@endfor
    }
@endif
@if(v.hasSensitiveField())

    @Override
    public String toString() {
        return "${v.name()}["@for(var e : ForSupport.of(v.fields())) + "@if(!e.isFirst()), @endif${e.get().name()}=" + ${e.get().toStringValue()}@endfor + "]";
    }
@endif
}
