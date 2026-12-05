package universidad.inicializacionperezosa;

import java.util.List;

/** Fuente de datos del catálogo (base de datos, archivo, servicio remoto...). Cargarla es costoso. */
public interface CargadorCatalogo {

    /** Lee todos los cursos de la fuente. */
    List<Curso> cargar();
}
