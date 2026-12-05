package universidad.inicializacionperezosa;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Contenedor de <b>inicialización perezosa</b> (Lazy Initialization) seguro para varios hilos.
 *
 * <p>No crea el valor al construirse: guarda solo <em>cómo</em> crearlo (un {@link Supplier}) y
 * lo crea la primera vez que alguien llama a {@link #obtener()}. Las siguientes llamadas reutilizan
 * el mismo objeto. Usa <b>doble verificación con {@code volatile}</b> para no pagar el costo de un
 * candado en cada acceso una vez inicializado.</p>
 *
 * @param <T> tipo del valor que se crea bajo demanda
 */
public final class Perezoso<T> {

    private final Supplier<? extends T> proveedor;

    /** {@code volatile} garantiza que otros hilos vean el valor ya completamente construido. */
    private volatile T valor;

    /**
     * Crea el contenedor sin inicializar nada todavía.
     *
     * @param proveedor cómo se crea el valor; se invocará como máximo una vez con éxito
     */
    public Perezoso(Supplier<? extends T> proveedor) {
        this.proveedor = Objects.requireNonNull(proveedor, "Falta el proveedor del valor.");
    }

    /**
     * Devuelve el valor, creándolo en la primera llamada.
     *
     * @throws IllegalStateException si el proveedor devuelve {@code null}
     */
    public T obtener() {
        T resultado = valor; // Una sola lectura volátil en el camino rápido.
        if (resultado == null) {
            // Camino lento: el candado solo se toma mientras el valor todavía no existe.
            synchronized (this) {
                resultado = valor; // Segunda verificación: otro hilo pudo inicializarlo mientras esperábamos.
                if (resultado == null) {
                    resultado = proveedor.get(); // Si lanza excepción, valor sigue en null y se podrá reintentar.
                    if (resultado == null) {
                        throw new IllegalStateException("El proveedor no puede devolver null.");
                    }
                    valor = resultado;
                }
            }
        }
        return resultado;
    }

    /** Indica si el valor ya fue creado (útil para pruebas y diagnóstico). */
    public boolean yaInicializado() {
        return valor != null;
    }
}
