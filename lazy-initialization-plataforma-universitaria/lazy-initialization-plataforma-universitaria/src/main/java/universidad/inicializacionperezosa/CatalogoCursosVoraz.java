package universidad.inicializacionperezosa;

import java.util.List;
import java.util.Objects;

/**
 * Versión <b>voraz</b> (eager) del catálogo, incluida solo como contraste: carga todo en el
 * constructor, aunque nadie consulte el catálogo después.
 */
public class CatalogoCursosVoraz {

    private final List<Curso> cursos;

    /** Carga inmediatamente; si la fuente es lenta o falla, el constructor también. */
    public CatalogoCursosVoraz(CargadorCatalogo cargador) {
        this.cursos = Objects.requireNonNull(cargador, "Falta el cargador del catálogo.").cargar();
    }

    /** Cantidad de cursos del catálogo. */
    public int cantidad() {
        return cursos.size();
    }
}
