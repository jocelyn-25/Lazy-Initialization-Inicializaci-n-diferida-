# Lazy Initialization (inicialización perezosa) en la plataforma universitaria

Caso de uso en Java del patrón **Lazy Initialization**: el catálogo de cursos de la plataforma se carga de la base de datos solo cuando alguien lo consulta por primera vez, y se reutiliza después.

## 1. Problema y caso de uso

**Problema:** Cargar el catálogo completo de cursos es lento. Si se hace al arrancar la plataforma, aunque nadie lo consulte, el arranque tarda más y una falla de la base de datos impide iniciar.

**Caso de uso (catálogo de cursos):**
- `CatalogoCursos` se construye sin tocar la fuente de datos; la primera consulta (`buscarPorClave`, `todos` o `cantidad`) dispara la carga.
- Las consultas siguientes reutilizan el catálogo ya cargado.
- Con muchos hilos simultáneos la carga ocurre una sola vez (doble verificación con `volatile`).
- Si la carga falla, el catálogo no queda corrupto y se puede reintentar.
- `CatalogoCursosVoraz` se incluye como contraste: carga todo en el constructor.

## 2. Patrón aplicado

| Rol | Clase en este proyecto | Responsabilidad |
|---|---|---|
| Contenedor perezoso | `Perezoso<T>` | Guarda cómo crear el valor y lo crea en el primer `obtener()` |
| Cliente | `CatalogoCursos` | Usa `Perezoso`; para quien lo consulta, la API es la de un catálogo ya cargado |
| Fuente costosa | `CargadorCatalogo`, `FuenteCatalogoSimulada` | Lectura lenta que puede fallar; cuenta cuántas cargas hubo |
| Contraste | `CatalogoCursosVoraz` | Versión que carga al construirse |

## 3. Decisiones de diseño clave

| Decisión | Por qué |
|---|---|
| Doble verificación con `volatile` | Camino rápido sin candado una vez creado, y una sola creación entre hilos |
| Al construir solo se guarda la receta (`Supplier`) | El constructor no paga el costo ni puede fallar por culpa de la fuente |
| Si el proveedor lanza una excepción, el valor queda sin asignar | Permite reintentar sin dejar un estado a medias |
| Rechazar `null` del proveedor | Un valor nulo se confundiría con «aún no inicializado» |
| Método `yaInicializado()` | Permite comprobar en las pruebas que no se cargó antes de tiempo |

## 4. Cuándo conviene Lazy Initialization

**Conviene cuando:**
- El recurso es caro de crear y puede que nunca se use.
- Quieres acelerar el arranque de la aplicación.
- El valor, una vez creado, no cambia.

**Tiene costos cuando:**
- El primer acceso es más lento que los demás.
- Con varios hilos exige sincronización cuidadosa (aquí, doble verificación).
- Los errores de carga aparecen tarde, en el primer uso y no al iniciar.

## 5. Estructura de carpetas

```text
├── README.md                                                # este archivo
├── docs/                                                    # documentación
│   ├── uml/                                                 # diagramas UML: fuente .puml y exportación PNG/SVG
│   │   ├── mermaid/                                         # fuente Mermaid usada para exportar
│   │   │   ├── diagrama_clases.mmd                          # diagrama de clases
│   │   │   └── diagrama_secuencia.mmd                       # diagrama de secuencia
│   │   ├── diagrama_clases.png                              # diagrama de clases
│   │   ├── diagrama_clases.puml                             # diagrama de clases
│   │   ├── diagrama_clases.svg                              # diagrama de clases
│   │   ├── diagrama_secuencia.png                           # diagrama de secuencia
│   │   ├── diagrama_secuencia.puml                          # diagrama de secuencia
│   │   └── diagrama_secuencia.svg                           # diagrama de secuencia
│   ├── flujo_agentico.md                                    # flujo de trabajo asistido
│   ├── infografia_patron.png                                # infografía del patrón
│   ├── infografia_patron.svg                                # fuente editable de la infografía
│   ├── resultado_pruebas.txt                                # salida real de las pruebas
│   └── salida_demostracion.txt                              # salida real de la demostración
├── scripts/                                                 # compilar, probar y ejecutar
│   ├── ejecutar.bat                                         # ídem (Windows)
│   ├── ejecutar.sh                                          # compila y ejecuta la demostración (Linux/macOS)
│   ├── probar.bat                                           # ídem (Windows)
│   └── probar.sh                                            # compila y ejecuta las pruebas (Linux/macOS)
├── src/                                                     # código fuente
│   ├── main/
│   │   └── java/
│   │       └── universidad/
│   │           └── inicializacionperezosa/                  # paquete del patrón y del caso de uso
│   │               ├── CargadorCatalogo.java                # interfaz: fuente de datos costosa del catálogo
│   │               ├── CatalogoCursos.java                  # Catálogo de cursos con carga perezosa
│   │               ├── CatalogoCursosVoraz.java             # contraste: catálogo que carga al construirse
│   │               ├── Curso.java                           # curso del catálogo (record)
│   │               ├── Demostracion.java                    # programa principal ejecutable
│   │               ├── FuenteCatalogoSimulada.java          # fuente simulada, lenta y que puede fallar
│   │               └── Perezoso.java                        # contenedor perezoso seguro para varios hilos
│   └── test/
│       └── java/
│           └── universidad/
│               └── inicializacionperezosa/                  # paquete del patrón y del caso de uso
│                   ├── pruebas/                             # paquete del marco de pruebas
│                   │   └── marco/                           # mini marco de pruebas propio
│                   │       ├── EjecutorPruebas.java         # punto de entrada de las pruebas
│                   │       └── SuiteDePruebas.java          # mini marco de pruebas en español
│                   ├── PruebasConcurrenciaYFallos.java      # pruebas de hilos y recuperación ante fallos
│                   ├── PruebasInicializacionDiferida.java   # pruebas: nada al construir, todo al primer acceso
│                   └── PruebasReutilizacion.java            # pruebas: el valor se reutiliza
└── .gitignore                                               # archivos que Git ignora
```

## 6. Requisitos

- **JDK 17 o superior** (el código usa `record` y *pattern matching* de `instanceof`). Comprueba con `java -version` y `javac -version`.
- No se necesita Maven, Gradle ni JUnit: las pruebas usan un mini marco propio incluido en `src/test`.
- Linux/macOS: `bash`. Windows: `cmd` o PowerShell.

## 7. Cómo ejecutar

```bash
# Linux / macOS
bash scripts/ejecutar.sh

# Windows
scripts\ejecutar.bat
```

Sin scripts (desde la raíz del repositorio, en Linux/macOS):

```bash
mkdir -p out/main
javac -encoding UTF-8 -d out/main $(find src/main/java -name "*.java")
java -cp out/main universidad.inicializacionperezosa.Demostracion
```

Salida esperada (`docs/salida_demostracion.txt`):

```text
=== Lazy Initialization: catálogo de cursos ===
Versión voraz  : cargas al arrancar = 1 (la base se leyó aunque nadie consultó nada)
Versión perezosa: cargas al arrancar = 0, ¿catálogo cargado? false
Primera consulta: Curso[clave=ISC-301, nombre=Patrones de diseño, creditos=6]
Después de la primera consulta: cargas = 1, ¿catálogo cargado? true
Después de más consultas: cargas = 1 (se reutiliza el catálogo)
```

## 8. Pruebas automatizadas

```bash
# Linux / macOS
bash scripts/probar.sh

# Windows
scripts\probar.bat
```

Sin scripts (desde la raíz, Linux/macOS):

```bash
mkdir -p out/main out/test
javac -encoding UTF-8 -d out/main $(find src/main/java -name "*.java")
javac -encoding UTF-8 -cp out/main -d out/test $(find src/test/java -name "*.java")
java -cp out/main:out/test universidad.inicializacionperezosa.pruebas.marco.EjecutorPruebas
```

El programa termina con código 0 si todas pasan y 1 si alguna falla. Resultado real (`docs/resultado_pruebas.txt`):

```text
Suite: Concurrencia y recuperación ante fallos
  [OK]    Con 16 hilos simultáneos la carga ocurre una sola vez y todos ven el mismo objeto
  [OK]    Si la carga falla, no queda inicializado y se puede reintentar
  [OK]    Un proveedor que devuelve null se rechaza y no deja valor guardado
  [OK]    Los argumentos nulos se rechazan al construir

Suite: Inicialización diferida: nada al construir, todo al primer acceso
  [OK]    Construir el catálogo no consulta la fuente de datos
  [OK]    La primera consulta dispara la carga
  [OK]    Perezoso no ejecuta el proveedor hasta el primer obtener
  [OK]    Contraste: la versión voraz sí carga al construirse
  [OK]    Con carga perezosa, un catálogo que nadie consulta nunca toca la base
  [OK]    El cliente usa la misma API que con un catálogo ya cargado

Suite: Reutilización del valor ya inicializado
  [OK]    Diez consultas seguidas cargan la fuente una sola vez
  [OK]    Perezoso devuelve siempre la misma instancia
  [OK]    El proveedor se ejecuta exactamente una vez
  [OK]    todos() entrega la misma lista cargada en cada llamada
  [OK]    Cada catálogo tiene su propia carga independiente

Resultado: 15 pruebas, 15 exitosas, 0 fallidas.
```

### Criterios de aceptación y pruebas que los cubren

> Estos criterios se propusieron a partir de la definición del patrón. Conviene contrastarlos con los que indique el profesor.

| # | Criterio de aceptación | Suite | Pruebas que lo verifican |
|---|---|---|---|
| 1 | Construir el objeto no crea el recurso | `PruebasInicializacionDiferida` | No consulta la fuente al construir; `Perezoso` no ejecuta el proveedor; contraste con la carga voraz |
| 2 | El primer acceso crea el recurso | `PruebasInicializacionDiferida` | La primera consulta dispara la carga |
| 3 | Después, el valor se reutiliza | `PruebasReutilizacion` | Diez consultas, una carga; misma instancia; proveedor ejecutado una vez |
| 4 | Con varios hilos se crea una sola vez | `PruebasConcurrenciaYFallos` | 16 hilos simultáneos: una carga y el mismo objeto |
| 5 | Si la creación falla, se puede reintentar | `PruebasConcurrenciaYFallos` | Fallo y reintento; proveedor que devuelve `null`; argumentos nulos |
| 6 | El cliente no nota la diferencia | `PruebasInicializacionDiferida` | Misma API: búsqueda, cantidad y lista de solo lectura |

**¿Las pruebas realmente detectan una violación del patrón?** Se comprobó con tres "mutaciones" temporales del código (no incluidas en el repositorio):

| Mutación | Pruebas que fallan |
|---|---|
| El valor no se guarda tras crearlo (se recrea en cada acceso) | 8 de 15 |
| El catálogo carga la fuente al construirse (carga voraz) | 4 de 15 |
| Se quita la segunda verificación dentro del candado (doble verificación rota) | 1 de 15 |

Con el código correcto pasan las 15.

## 9. UML

Fuentes PlantUML y exportaciones en [`docs/uml/`](docs/uml/).

**Diagrama de clases** (roles del patrón):

![Diagrama de clases](docs/uml/diagrama_clases.png)

**Diagrama de secuencia:**

![Diagrama de secuencia](docs/uml/diagrama_secuencia.png)

> Nota: las exportaciones PNG/SVG se generaron con Mermaid a partir de una versión equivalente de los diagramas (`docs/uml/mermaid/`).
> Para exportar desde las fuentes `.puml` con PlantUML: `plantuml -tpng docs/uml/*.puml` (o pegarlas en <https://www.plantuml.com/plantuml>).

## 10. Infografía

![Infografía de Lazy Initialization](docs/infografia_patron.png)

Archivo: [`docs/infografia_patron.png`](docs/infografia_patron.png) (fuente editable: [`docs/infografia_patron.svg`](docs/infografia_patron.svg)).

## 11. Flujo de trabajo asistido

El proceso de construcción con asistencia de IA, las herramientas usadas y la validación humana están en [`docs/flujo_agentico.md`](docs/flujo_agentico.md).
