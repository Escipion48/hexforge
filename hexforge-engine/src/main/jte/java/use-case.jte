@import io.github.escipion48.hexforge.engine.view.UseCaseView
@param UseCaseView v
package ${v.packageName()};

@for(String i : v.imports())
import ${i};
@endfor

/**
 * Executes {@link ${v.input()}}.
@if(!v.exceptions().isEmpty())
 *
 * <p>Can fail with @for(int i = 0; i < v.exceptions().size(); i++)@if(i > 0), @endif{@link ${v.exceptions().get(i)}}@endfor.
@endif
 */
public interface ${v.name()} extends ${v.useCase()}<${v.input()}, ${v.output()}> {}
