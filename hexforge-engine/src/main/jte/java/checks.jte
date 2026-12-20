@import io.github.escipion48.hexforge.engine.view.FieldView
@import java.util.List
@param List<FieldView> fields
@for(FieldView f : fields)
@if(f.nullChecked())
Objects.requireNonNull(${f.name()}, "${f.name()} should not be null");
@endif
@endfor
@for(FieldView f : fields)
@if(f.notBlank())
if (${f.guard()}${f.name()}.isBlank()) {
    throw new IllegalArgumentException("${f.name()} should not be blank");
}
@endif
@if(f.min() != null)
if (${f.guard()}@if(f.bigDecimal())${f.name()}.compareTo(BigDecimal.valueOf(${FieldView.literal(f.min())})) < 0@else${f.name()} < ${FieldView.literal(f.min())}@endif) {
    throw new IllegalArgumentException("${f.name()} should be at least ${f.min()}");
}
@endif
@if(f.max() != null)
if (${f.guard()}@if(f.bigDecimal())${f.name()}.compareTo(BigDecimal.valueOf(${FieldView.literal(f.max())})) > 0@else${f.name()} > ${FieldView.literal(f.max())}@endif) {
    throw new IllegalArgumentException("${f.name()} should be at most ${f.max()}");
}
@endif
@if(f.sizeAccessor() != null)
if (${f.guard()}(@if(f.sizeMin() != null)${f.name()}.${f.sizeAccessor()} < ${FieldView.literal(f.sizeMin())}@endif@if(f.sizeMin() != null && f.sizeMax() != null) || @endif@if(f.sizeMax() != null)${f.name()}.${f.sizeAccessor()} > ${FieldView.literal(f.sizeMax())}@endif)) {
    throw new IllegalArgumentException("${f.sizeMessage()}");
}
@endif
@if(f.patternConstant() != null)
if (${f.guard()}!${f.patternConstant()}.matcher(${f.name()}).matches()) {
    throw new IllegalArgumentException("${f.name()} should match " + ${f.patternConstant()}.pattern());
}
@endif
@endfor
