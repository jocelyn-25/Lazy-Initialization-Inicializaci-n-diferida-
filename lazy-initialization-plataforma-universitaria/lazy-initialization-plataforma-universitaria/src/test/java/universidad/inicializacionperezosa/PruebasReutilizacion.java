package universidad.inicializacionperezosa;

import java.util.concurrent.atomic.AtomicInteger;
import universidad.inicializacionperezosa.pruebas.marco.SuiteDePruebas;

/** Criterio 3: una vez inicializado, el valor se reutiliza y el proveedor no vuelve a ejecutarse. */
public class PruebasReutilizacion extends SuiteDePruebas {

    @Override
    public String nombreSuite() { return "Reutilización del valor ya inicializado"; }

    @Override
    protected void definirPruebas() {

        prueba("Diez consultas seguidas cargan la fuente una sola vez", () -> {
            FuenteCatalogoSimulada fuente = new FuenteCatalogoSimulada();
            CatalogoCursos catalogo = new CatalogoCursos(fuente);
            for (int i = 0; i < 10; i++) {
                catalogo.buscarPorClave("ISC-201");
            }
            afirmarIgual(1, fuente.getCargas(), "Solo una carga para diez consultas");
        });

        prueba("Perezoso devuelve siempre la misma instancia", () -> {
            Perezoso<Object> perezoso = new Perezoso<>(Object::new);
            Object primera = perezoso.obtener();
            afirmarMismo(primera, perezoso.obtener(), "Segundo obtener");
            afirmarMismo(primera, perezoso.obtener(), "Tercer obtener");
        });

        prueba("El proveedor se ejecuta exactamente una vez", () -> {
            AtomicInteger llamadas = new AtomicInteger();
            Perezoso<Integer> perezoso = new Perezoso<>(llamadas::incrementAndGet);
            perezoso.obtener();
            perezoso.obtener();
            perezoso.obtener();
            afirmarIgual(1, llamadas.get(), "Una sola ejecución del proveedor");
        });

        prueba("todos() entrega la misma lista cargada en cada llamada", () -> {
            CatalogoCursos catalogo = new CatalogoCursos(new FuenteCatalogoSimulada());
            afirmarMismo(catalogo.todos(), catalogo.todos(), "La lista se reutiliza");
        });

        prueba("Cada catálogo tiene su propia carga independiente", () -> {
            FuenteCatalogoSimulada fuenteA = new FuenteCatalogoSimulada();
            FuenteCatalogoSimulada fuenteB = new FuenteCatalogoSimulada();
            CatalogoCursos a = new CatalogoCursos(fuenteA);
            CatalogoCursos b = new CatalogoCursos(fuenteB);
            a.cantidad();
            afirmarIgual(1, fuenteA.getCargas(), "A se cargó");
            afirmarIgual(0, fuenteB.getCargas(), "B sigue sin cargarse");
            afirmar(!b.catalogoCargado(), "B no figura como cargado");
        });
    }
}
