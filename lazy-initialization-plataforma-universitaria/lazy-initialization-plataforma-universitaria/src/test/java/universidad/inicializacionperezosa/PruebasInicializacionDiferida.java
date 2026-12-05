package universidad.inicializacionperezosa;

import java.util.concurrent.atomic.AtomicInteger;
import universidad.inicializacionperezosa.pruebas.marco.SuiteDePruebas;

/**
 * Criterios 1 y 2: el recurso costoso NO se crea al construir el objeto y SÍ se crea en el primer acceso,
 * sin que el cliente note la diferencia en la API.
 */
public class PruebasInicializacionDiferida extends SuiteDePruebas {

    @Override
    public String nombreSuite() { return "Inicialización diferida: nada al construir, todo al primer acceso"; }

    @Override
    protected void definirPruebas() {

        prueba("Construir el catálogo no consulta la fuente de datos", () -> {
            FuenteCatalogoSimulada fuente = new FuenteCatalogoSimulada();
            CatalogoCursos catalogo = new CatalogoCursos(fuente);
            afirmarIgual(0, fuente.getCargas(), "No debe haber cargas al construir");
            afirmar(!catalogo.catalogoCargado(), "El catálogo no debe figurar como cargado");
        });

        prueba("La primera consulta dispara la carga", () -> {
            FuenteCatalogoSimulada fuente = new FuenteCatalogoSimulada();
            CatalogoCursos catalogo = new CatalogoCursos(fuente);
            catalogo.buscarPorClave("ISC-101");
            afirmarIgual(1, fuente.getCargas(), "La primera consulta debe cargar una vez");
            afirmar(catalogo.catalogoCargado(), "Después de consultar, el catálogo está cargado");
        });

        prueba("Perezoso no ejecuta el proveedor hasta el primer obtener", () -> {
            AtomicInteger llamadas = new AtomicInteger();
            Perezoso<String> perezoso = new Perezoso<>(() -> {
                llamadas.incrementAndGet();
                return "valor";
            });
            afirmarIgual(0, llamadas.get(), "Al crear el contenedor no se llama al proveedor");
            afirmar(!perezoso.yaInicializado(), "Aún no está inicializado");
            afirmarIgual("valor", perezoso.obtener(), "El primer obtener entrega el valor");
            afirmar(perezoso.yaInicializado(), "Ya está inicializado");
        });

        prueba("Contraste: la versión voraz sí carga al construirse", () -> {
            FuenteCatalogoSimulada fuente = new FuenteCatalogoSimulada();
            new CatalogoCursosVoraz(fuente);
            afirmarIgual(1, fuente.getCargas(), "El catálogo voraz carga en el constructor");
        });

        prueba("Con carga perezosa, un catálogo que nadie consulta nunca toca la base", () -> {
            FuenteCatalogoSimulada fuente = new FuenteCatalogoSimulada();
            new CatalogoCursos(fuente);
            new CatalogoCursos(fuente);
            afirmarIgual(0, fuente.getCargas(), "Dos catálogos sin consultar: cero cargas");
        });

        prueba("El cliente usa la misma API que con un catálogo ya cargado", () -> {
            CatalogoCursos catalogo = new CatalogoCursos(new FuenteCatalogoSimulada());
            afirmarIgual("Patrones de diseño", catalogo.buscarPorClave("ISC-301").orElseThrow().nombre(), "Busca por clave");
            afirmar(catalogo.buscarPorClave("XXX-000").isEmpty(), "Clave inexistente devuelve vacío");
            afirmarIgual(3, catalogo.cantidad(), "Cantidad de cursos");
            afirmarLanza(UnsupportedOperationException.class, () -> catalogo.todos().add(null),
                    "La lista entregada es de solo lectura");
        });
    }
}
