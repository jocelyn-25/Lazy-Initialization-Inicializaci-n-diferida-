package universidad.inicializacionperezosa;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Catálogo de cursos con <b>carga perezosa</b>: abrir la plataforma no lee la base de datos;
 * esa lectura ocurre solo cuando alguien consulta el catálogo por primera vez. Para quien lo usa
 * la API es idéntica a la de un catálogo ya cargado.
 */
public class CatalogoCursos {

    private final Perezoso<List<Curso>> cursos;

    /** Recibe la fuente de datos, pero no la consulta todavía. */
    public CatalogoCursos(CargadorCatalogo cargador) {
        Objects.requireNonNull(cargador, "Falta el cargador del catálogo.");
        this.cursos = new Perezoso<>(cargador::cargar); // Solo se guarda la receta.
    }

    /** Busca un curso por clave; la primera consulta dispara la carga. */
    public Optional<Curso> buscarPorClave(String clave) {
        return cursos.obtener().stream().filter(c -> c.clave().equals(clave)).findFirst();
    }

    /** Todos los cursos, en una lista de solo lectura. */
    public List<Curso> todos() {
        return cursos.obtener();
    }

    /** Cantidad de cursos del catálogo. */
    public int cantidad() {
        return cursos.obtener().size();
    }

    /** Indica si el catálogo ya se cargó (para diagnóstico y pruebas). */
    public boolean catalogoCargado() {
        return cursos.yaInicializado();
    }
}
