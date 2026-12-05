package universidad.inicializacionperezosa;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Fuente simulada y lenta del catálogo: cuenta cuántas veces se cargó, puede tardar un
 * tiempo configurable y puede fallar las primeras veces (para probar el reintento).
 */
public class FuenteCatalogoSimulada implements CargadorCatalogo {

    private final AtomicInteger cargas = new AtomicInteger();
    private final long retardoMilisegundos;
    private final AtomicInteger fallosPendientes;

    /** Fuente instantánea que nunca falla. */
    public FuenteCatalogoSimulada() {
        this(0, 0);
    }

    /**
     * @param retardoMilisegundos tiempo que tarda cada carga (simula una base de datos lenta)
     * @param fallosIniciales     cuántas cargas seguidas fallarán antes de funcionar
     */
    public FuenteCatalogoSimulada(long retardoMilisegundos, int fallosIniciales) {
        this.retardoMilisegundos = retardoMilisegundos;
        this.fallosPendientes = new AtomicInteger(fallosIniciales);
    }

    @Override
    public List<Curso> cargar() {
        cargas.incrementAndGet();
        if (retardoMilisegundos > 0) {
            try {
                Thread.sleep(retardoMilisegundos); // Simula la lectura costosa.
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        if (fallosPendientes.getAndUpdate(n -> n > 0 ? n - 1 : 0) > 0) {
            throw new IllegalStateException("Base de datos no disponible.");
        }
        return List.of(
                new Curso("ISC-101", "Programación", 8),
                new Curso("ISC-201", "Bases de datos", 6),
                new Curso("ISC-301", "Patrones de diseño", 6));
    }

    /** Número de veces que se intentó cargar (incluye intentos fallidos). */
    public int getCargas() {
        return cargas.get();
    }
}
