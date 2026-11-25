
# ⚔️ Saint Seiya: Final Battle

Un sistema de combate interactivo por turnos y simulación automática desarrollado en **Java**, respaldado por una base de datos **MySQL 8.0** desplegada mediante contenedores **Docker** y administrada con **phpMyAdmin**, con una interfaz gráfica de escritorio desarrollada bajo una arquitectura **MVC** de ventana única, persistencia con **JPA (Hibernate)**, soporte **CRUD**, **transacciones** (`commit` / `rollback`) y protección frente a **SQL Injection**.

---

## 🛠️ Arquitectura y Tecnologías

- **Lenguaje:** Java 17+ (Programación Orientada a Objetos, Patrón DAO, Arquitectura MVC, JPA)
- **Interfaz Gráfica (GUI):** Java Swing bajo patrón de **Ventana Única (`JFrame` + `CardLayout`)** desacoplando lógica y modelo de la capa visual.
- **Base de Datos:** MySQL 8.0 (`saint_seiya_db`, motor `InnoDB`)
- **Persistencia:** JPA (Jakarta Persistence 3) con **Hibernate 6** como proveedor y `mysql-connector-j` como driver; dependencias gestionadas con **Maven** (`pom.xml`)
- **Infraestructura:** Docker & Docker Compose
- **Administración BD:** phpMyAdmin (Puerto `8081`)
- **Entorno:** IntelliJ IDEA (`DockerDeBronce [SaintDocker]`)

---

## 📂 Estructura del Proyecto

```text
DockerDeBronce/
├── lib/                                 # (heredado) ya no se usa: el driver llega por Maven
├── out/                                 # Salida de compilación del IDE
├── recursos/                            # Fondos de escenarios, sprites/avatares y botones PNG
├── src/
│   ├── conexion/
│   │   └── JPAUtil.java                   # EntityManagerFactory único (unidad SaintSeiyaPU)
│   ├── dao/
│   │   ├── CaballeroDAO.java              # Consultas JPQL de caballeros
│   │   ├── ConsultasDAO.java              # 3 consultas JPQL: historial, ranking (OneToMany) y armaduras (OneToOne)
│   │   ├── EscenarioDAO.java              # Consultas JPQL de escenarios
│   │   └── SantuarioDAO.java              # CRUD, consultas con parámetros con nombre y transacciones con EntityManager
│   ├── logica/
│   │   └── ConfiguracionCombate.java      # Preparación de combates y modos de juego
│   ├── modelo/
│   │   ├── Caballero.java                 # @Entity tabla `caballero` (estadísticas, victorias, derrotas)
│   │   ├── Armadura.java                  # @Entity tabla `armadura` (@OneToOne con Caballero)
│   │   ├── Combate.java                   # @Entity tabla `combate` (@ManyToOne a ganador, perdedor y escenario)
│   │   ├── Escenario.java                 # @Entity tabla `escenarios`
│   │   └── GestorPartida.java             # Carga y gestión del catálogo en memoria
│   ├── pruebas/
│   │   └── PruebasBD.java                 # Utilidad interactiva con Scanner para CRUD y transacciones
│   ├── vista/
│   │   ├── EscaladoUI.java                # Utilidades de escalado visual para la interfaz
│   │   ├── MainMenu.java                  # Cuadrícula 2x2 de botones PNG escalados y selección de modos
│   │   ├── PanelSeleccionExhibicion.java  # Selección manual de combatientes para exhibición
│   │   ├── VentanaCombate.java            # Arena de combate, turnos, crónica y guardado transaccional
│   │   └── VentanaPrincipal.java          # Contenedor JFrame único gobernado por CardLayout
│   ├── META-INF/
│   │   └── persistence.xml                # Configuración JPA: conexión MySQL y entidades
│   └── Main.java                          # Punto de entrada de la aplicación Swing
├── .gitignore
├── sql/
│   └── armadura.sql                       # Crea la tabla `armadura` y le asigna una a cada caballero
├── pom.xml                              # Dependencias Maven (Hibernate + driver MySQL)
├── README.md
└── SaintDocker.iml
```

---

## 🚀 Despliegue del Entorno (Docker)

El entorno de base de datos se gestiona mediante Docker / Docker Compose.

### Levantamiento del entorno

```bash
docker compose up -d
```

- **MySQL:** Puerto `3306` (base de datos `saint_seiya_db`)
- **phpMyAdmin:** `http://localhost:8081` (Acceso web para gestión e importación del dump `.sql`)

---

## 📊 Modelo de Datos (`saint_seiya_db`)

La base de datos gestiona las tablas `caballero`, `escenarios`, `combate` y `armadura`:

### Tabla `caballero`

- `id`: Identificador único (`INT`, `PK`, `AUTO_INCREMENT`)
- `nombre`: Nombre del caballero (`VARCHAR(50)`)
- `constelacion`: Constelación protectora, ej. Pegaso (`VARCHAR(50)`)
- `rango`: Jerarquía dentro del Santuario, ej. Bronce / Oro (`VARCHAR(30)`)
- `hp`: Puntos de vida máximos (`INT`)
- `pts_ataque`: Valor de ataque estándar (`INT`)
- `tecnica_especial`: Nombre del ataque especial (`VARCHAR(100)`)
- `pts_especial`: Valor de daño de la técnica especial (`INT`)
- `nombre_ataque`: Nombre del ataque estándar (`VARCHAR(100)`)
- `victorias`: Contador acumulado de victorias (`INT`, `DEFAULT 0`)
- `derrotas`: Contador acumulado de derrotas (`INT`, `DEFAULT 0`)

### Tabla `escenarios`

- `id`: Identificador único del escenario (`INT`, `PK`)
- `nombre`: Nombre del escenario (`VARCHAR(50)`)
- `archivo_imagen`: Nombre de archivo de fondo asociado (`VARCHAR(50)`)

### Tabla `armadura`

- `id`: Identificador único (`INT`, `PK`, `AUTO_INCREMENT`)
- `nombre`: Nombre de la armadura, ej. Armadura de Pegaso (`VARCHAR(50)`)
- `material`: Categoría de la armadura (`VARCHAR(30)`)
- `defensa`: Puntos de defensa (`INT`)
- `id_caballero`: Clave foránea hacia `caballero(id)`, **`UNIQUE`** (`ON DELETE CASCADE ON UPDATE CASCADE`)

> Se crea con `sql/armadura.sql` (ejecutarlo en phpMyAdmin antes de arrancar el juego).

### Tabla `combate`

- `id`: Identificador único del combate (`INT`, `PK`, `AUTO_INCREMENT`)
- `id_ganador`: Clave foránea hacia `caballero(id)` (`ON DELETE CASCADE ON UPDATE CASCADE`)
- `id_perdedor`: Clave foránea hacia `caballero(id)` (`ON DELETE CASCADE ON UPDATE CASCADE`)
- `id_escenario`: Clave foránea hacia `escenarios(id)` (`ON DELETE SET NULL ON UPDATE CASCADE`)
- `fecha_combate`: Marca de tiempo del registro (`TIMESTAMP DEFAULT CURRENT_TIMESTAMP`)

---

## 🔗 Relaciones JPA

| Relación | Entidades | Cómo se mapea |
|---|---|---|
| **One to One** | `Caballero` ↔ `Armadura` | `Armadura.caballero` (`@OneToOne` + `@JoinColumn(unique = true)`, lado propietario) y `Caballero.armadura` (`mappedBy`, `cascade = ALL`) |
| **One to Many** | `Caballero` → `Combate` | `Caballero.combatesGanados` (`@OneToMany(mappedBy = "ganador")`), inverso de `Combate.ganador` |
| Many to One | `Combate` → `Caballero` (ganador y perdedor), `Combate` → `Escenario` | `@ManyToOne` + `@JoinColumn` |

### Consultas (`ConsultasDAO`, accesibles desde `PruebasBD`)

1. **Historial de un caballero:** `JOIN FETCH` de ganador, perdedor y escenario, filtrando por `ganador.id = :id OR perdedor.id = :id` y ordenando por fecha.
2. **Ranking de victorias:** `LEFT JOIN c.combatesGanados` con `COUNT` y `GROUP BY` (usa la relación One to Many).
3. **Caballeros de un rango con su armadura:** `JOIN FETCH c.armadura` filtrando por `:rango` y ordenando por defensa (usa la relación One to One).

---

## 🔐 Persistencia, Seguridad y Transacciones

- **Operaciones CRUD (`SantuarioDAO`):** soporte para crear (`persist`), buscar/consultar (JPQL), actualizar estadísticas (entidad gestionada + `commit`) y borrar (`remove`), manteniendo `ON DELETE CASCADE` en las claves foráneas hacia `caballero` para que se conserve al exportar/importar la base de datos.
- **Prevención de SQL Injection:** todas las consultas JPQL emplean parámetros con nombre (`:filtro`, `:texto`), evitando concatenar entradas del usuario directamente en cadenas de consulta.
- **Transacciones (`EntityTransaction`: `begin()` / `commit()` / `rollback()`):**
    - Al finalizar una pelea en `VentanaCombate`, se persiste la entidad `Combate` y se actualizan `victorias` y `derrotas` de los `Caballero` dentro de una única transacción, resolviendo el escenario de forma segura para evitar fallos de coincidencia de IDs.
    - El reseteo de estadísticas (`victorias = 0, derrotas = 0` y borrado opcional del historial de combates) también se ejecuta como transacción atómica, haciendo `rollback()` ante cualquier error (con `UPDATE`/`DELETE` masivos en JPQL).
- **Pruebas en consola (`PruebasBD`):** utilidad interactiva con `Scanner` para comprobar en directo el CRUD, las transacciones (`COMMIT` / `ROLLBACK`) y el reseteo de marcadores.

---

## 📋 Hitos de Desarrollo y Hoja de Ruta (Roadmap)

### 🟢 Fase 1: Backend, Persistencia y Lógica de Combate

- [x] Persistencia con JPA/Hibernate (`JPAUtil`, `persistence.xml`) y acceso a datos mediante `CaballeroDAO`, `EscenarioDAO` y `SantuarioDAO`.
- [x] Carga centralizada del catálogo en memoria (`GestorPartida`) y entidades `Caballero` / `Escenario`.
- [x] Gestión de vida actual, turno a turno, cálculo de daño, defensa y resolución de combates (`ConfiguracionCombate` / `VentanaCombate`).
- [x] Sistema de cargas de energía / racha de básicos para habilitar la `tecnica_especial`.
- [x] CRUD con `EntityManager` y JPQL, registro transaccional de combates al final de la pelea, reseteo de estadísticas y pruebas interactivas en `PruebasBD` con `Scanner`.

### 🟢 Fase 2: Arquitectura GUI y Modos de Juego

- [x] **Migración a Ventana Única (`VentanaPrincipal`):** Interfaz Swing unificada mediante `CardLayout` y pantalla completa (`F11`).
- [x] **Desacoplamiento MVC:** Separación entre `modelo`, `logica`, `dao`, `conexion` y `vista`.
- [x] **Modo Aleatorio Automático:** Selección automatizada de combatientes y escenario.
- [x] **Modo Exhibición (Elección Manual):** Selección mediante `PanelSeleccionExhibicion` y enfrentamiento por turnos.
- [ ] **Modo 12 Templos:** Progresión secuencial a través de las doce casas del Santuario.

### 🟡 Fase 3: Mejoras Visuales en la Arena de Combate

- [x] **Consola/Log de Combate Visual:** Crónica integrada en `VentanaCombate` con los eventos del combate y el estado de la transacción (`COMMIT` / `ROLLBACK`).
- [x] **Barras de Vida Gráficas (`JProgressBar`):** Indicadores visuales dinámicos de HP para ambos combatientes.
- [x] **Recursos Multimedia y Menú:** Menú en cuadrícula 2x2 con botones PNG escalados, soporte de `EscaladoUI`, fondos en `recursos/` y avatares/sprites de combatientes.
- [ ] **Transformaciones Dinámicas en Combate:** Mecánica avanzada para que determinados caballeros cambien de forma (avatar y estadísticas) al ejecutar su ataque especial.
    - *Ejemplos planeados:* Seiya vistiendo temporalmente la Armadura de Oro de Sagitario o el anciano Dohko revelando su verdadera forma de caballero de oro de Libra.
    - *(Requiere integración de nuevos sprites/avatares y ampliación de la lógica de turnos y estados).*

---

## ⚙️ Portabilidad y Ejecución del Proyecto

Este proyecto está diseñado para ser totalmente ejecutable de forma local y offline:

1. Levantar el entorno con `docker compose up -d` y cargar `saint_seiya_db` desde phpMyAdmin (`http://localhost:8081`).
2. Ejecutar `sql/armadura.sql` en phpMyAdmin para crear la tabla `armadura`.
3. Abrir `DockerDeBronce` en IntelliJ IDEA y cargar el `pom.xml` como proyecto Maven (clic derecho → *Add as Maven Project*) para descargar Hibernate y el driver MySQL.
4. Ejecutar **`Main.java`** para iniciar el juego en Swing, o **`PruebasBD.java`** para probar el CRUD y las transacciones por consola.
