package universidad.inicializacionperezosa.pruebas.marco;

import java.util.List;
import universidad.inicializacionperezosa.PruebasConcurrenciaYFallos;
import universidad.inicializacionperezosa.PruebasInicializacionDiferida;
import universidad.inicializacionperezosa.PruebasReutilizacion;

/**
 * Punto de entrada de las pruebas automatizadas: ejecuta todas las suites, imprime el resultado de cada
 * prueba y termina con código 0 si todas pasan (o 1 si alguna falla), de modo que se pueda usar en scripts.
 */
public class EjecutorPruebas {

    /** Ejecuta todas las suites e imprime el resumen. */
    public static void main(String[] args) {
        // Cada suite cubre un criterio de aceptación distinto del caso de uso.
        List<SuiteDePruebas> suites = List.of(
                new PruebasConcurrenciaYFallos(),
                new PruebasInicializacionDiferida(),
                new PruebasReutilizacion());

        int total = 0;
        int fallidas = 0;
        for (SuiteDePruebas suite : suites) {
            System.out.println();
            System.out.println("Suite: " + suite.nombreSuite());
            for (SuiteDePruebas.ResultadoPrueba r : suite.ejecutar()) {
                total++;
                if (r.exitosa()) {
                    System.out.println("  [OK]    " + r.nombre());
                } else {
                    fallidas++;
                    System.out.println("  [FALLO] " + r.nombre() + " -> " + r.detalle());
                }
            }
        }
        System.out.println();
        System.out.println("Resultado: " + total + " pruebas, " + (total - fallidas) + " exitosas, "
                + fallidas + " fallidas.");
        System.exit(fallidas == 0 ? 0 : 1);
    }
}
