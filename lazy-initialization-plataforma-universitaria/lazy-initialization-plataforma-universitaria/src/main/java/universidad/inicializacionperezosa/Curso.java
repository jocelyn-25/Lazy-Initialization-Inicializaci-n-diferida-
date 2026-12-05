package universidad.inicializacionperezosa;

/**
 * Curso del catálogo de la plataforma universitaria.
 *
 * @param clave    clave única del curso
 * @param nombre   nombre del curso
 * @param creditos créditos del curso
 */
public record Curso(String clave, String nombre, int creditos) { }
