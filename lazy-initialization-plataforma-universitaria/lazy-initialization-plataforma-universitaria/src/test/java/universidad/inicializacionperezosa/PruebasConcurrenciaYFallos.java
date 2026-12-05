package universidad.inicializacionperezosa;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import universidad.inicializacionperezosa.pruebas.marco.SuiteDePruebas;

/**
 * Criterios 4 y 5: con muchos hilos simultáneos el valor se crea una sola vez, y si la creación falla el
 * objeto no queda corrupto y puede reintentarse.
 */
public class PruebasConcurrenciaYFallos extends SuiteDePruebas {

    @Override
    public String nombreSuite() { return "Concurrencia y recuperación ante fallos"; }

    @Override
    protected void definirPruebas() {

        prueba("Con 16 hilos simultáneos la carga ocurre una sola vez y todos ven el mismo objeto", () -> {
            FuenteCatalogoSimulada fuente = new FuenteCatalogoSimulada(80, 0); // Carga lenta: aumenta la carrera.
            CatalogoCursos catalogo = new CatalogoCursos(fuente);
            int hilos = 16;
            CountDownLatch salida = new CountDownLatch(1); // Todos los hilos arrancan a la vez.
            List<Object> listas = Collections.synchronizedList(new ArrayList<>());
            List<Thread> lanzados = new ArrayList<>();
            for (int i = 0; i < hilos; i++) {
                Thread hilo = new Thread(() -> {
                    try {
                        salida.await();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    listas.add(catalogo.todos());
                });
                lanzados.add(hilo);
                hilo.start();
            }
            salida.countDown();
            for (Thread hilo : lanzados) {
                hilo.join();
            }
            afirmarIgual(1, fuente.getCargas(), "Debe haber una sola carga con 16 hilos");
            afirmarIgual(hilos, listas.size(), "Todos los hilos obtuvieron resultado");
            for (Object lista : listas) {
                afirmarMismo(listas.get(0), lista, "Todos los hilos reciben la misma lista");
            }
        });

        prueba("Si la carga falla, no queda inicializado y se puede reintentar", () -> {
            FuenteCatalogoSimulada fuente = new FuenteCatalogoSimulada(0, 1); // Falla solo la primera vez.
            CatalogoCursos catalogo = new CatalogoCursos(fuente);
            afirmarLanza(IllegalStateException.class, () -> catalogo.cantidad(), "La primera carga falla");
            afirmar(!catalogo.catalogoCargado(), "Tras el fallo no debe figurar como cargado");
            afirmarIgual(3, catalogo.cantidad(), "El reintento funciona");
            afirmar(catalogo.catalogoCargado(), "Ahora sí está cargado");
            afirmarIgual(2, fuente.getCargas(), "Hubo un intento fallido y uno exitoso");
        });

        prueba("Un proveedor que devuelve null se rechaza y no deja valor guardado", () -> {
            Perezoso<String> perezoso = new Perezoso<>(() -> null);
            afirmarLanza(IllegalStateException.class, perezoso::obtener, "null no es un valor válido");
            afirmar(!perezoso.yaInicializado(), "No debe quedar inicializado");
        });

        prueba("Los argumentos nulos se rechazan al construir", () -> {
            afirmarLanza(NullPointerException.class, () -> new Perezoso<String>(null), "Proveedor nulo");
            afirmarLanza(NullPointerException.class, () -> new CatalogoCursos(null), "Cargador nulo");
            afirmarLanza(NullPointerException.class, () -> new CatalogoCursosVoraz(null), "Cargador nulo (voraz)");
        });
    }
}
