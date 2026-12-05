package universidad.inicializacionperezosa;

/** Demostración ejecutable de Lazy Initialization: arranque de la plataforma con catálogo perezoso. */
public class Demostracion {

    /** Punto de entrada: compara el arranque voraz con el perezoso e imprime cuántas cargas hubo. */
    public static void main(String[] args) {
        System.out.println("=== Lazy Initialization: catálogo de cursos ===");

        FuenteCatalogoSimulada fuenteVoraz = new FuenteCatalogoSimulada(100, 0);
        new CatalogoCursosVoraz(fuenteVoraz);
        System.out.println("Versión voraz  : cargas al arrancar = " + fuenteVoraz.getCargas()
                + " (la base se leyó aunque nadie consultó nada)");

        FuenteCatalogoSimulada fuente = new FuenteCatalogoSimulada(100, 0);
        CatalogoCursos catalogo = new CatalogoCursos(fuente);
        System.out.println("Versión perezosa: cargas al arrancar = " + fuente.getCargas()
                + ", ¿catálogo cargado? " + catalogo.catalogoCargado());

        System.out.println("Primera consulta: " + catalogo.buscarPorClave("ISC-301").orElseThrow());
        System.out.println("Después de la primera consulta: cargas = " + fuente.getCargas()
                + ", ¿catálogo cargado? " + catalogo.catalogoCargado());

        catalogo.cantidad();
        catalogo.todos();
        System.out.println("Después de más consultas: cargas = " + fuente.getCargas() + " (se reutiliza el catálogo)");
    }
}
