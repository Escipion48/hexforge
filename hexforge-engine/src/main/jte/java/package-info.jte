@import io.github.escipion48.hexforge.engine.view.SimpleTypeView
@param SimpleTypeView v
/** ${v.text()} */
@for(String a : v.annotations())
${a}
@endfor
package ${v.packageName()};

@for(String i : v.imports())
import ${i};
@endfor
