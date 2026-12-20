@import io.github.escipion48.hexforge.engine.view.FieldView
@import java.util.List
@param List<FieldView> fields
@for(FieldView f : fields)
@if(f.mutableCopy() != null)
this.${f.name()} = @if(f.nullable())${f.name()} == null ? null : @endifnew ${f.mutableCopy()}<>(${f.name()});
@else
this.${f.name()} = ${f.name()};
@endif
@endfor
