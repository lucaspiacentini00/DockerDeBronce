# ⚔️ Saint Seiya: Tactical Turn-Based Combat

Un sistema de combate interactivo por turnos desarrollado en **Java**, respaldado por una base de datos **MySQL** desplegada mediante contenedores **Docker** y administrada con **phpMyAdmin**, con una interfaz gráfica de escritorio moderna desarrollada bajo una arquitectura **MVC** de ventana única.

---

## 🛠️ Arquitectura y Tecnologías

* **Lenguaje:** Java 17+ (Programación Orientada a Objetos, Patrón DAO, Arquitectura MVC)
* **Interfaz Gráfica (GUI):** Java Swing bajo patrón de **Ventana Única (`JFrame` + `CardLayout`)** con bajo acoplamiento estricto (lógica de negocio totalmente desacoplada de la capa visual).
* **Base de Datos:** MySQL 8.0
* **Conector BD:** `mysql-connector-j-8.4.0.jar`
* **Infraestructura:** Docker & Docker Compose
* **Administración BD:** phpMyAdmin (Puerto `8081`)
* **Desarrollo:** IDE agnóstico (IntelliJ IDEA / Visual Studio Code / NetBeans)

---

## 📂 Estructura del Proyecto

```text
src/
│
├── Main.java                  # Punto de entrada de la aplicación (hilo seguro Swing EDT)
│
├── conexion/                  # Gestión de conectividad con la base de datos
│   └── ConexionBD.java        # Singleton / Gestor de conexión JDBC a MySQL
│
├── dao/                       # Capa de Acceso a Datos (Data Access Object)
│   └── CaballeroDAO.java      # Consultas SQL y mapeo relacional a objetos Caballero
│
├── modelo/                    # Entidades de dominio y estado de la partida
│   ├── Caballero.java         # Modelo de datos y estadísticas base del combatiente
│   └── GestorPartida.java     # Catálogo en memoria y control centralizado de datos
│
├── logica/                    # Motor de combate y reglas (Sin dependencias de UI)
│   ├── CombateAuto.java       # Lógica de resolución de turnos y simulación automática
│   └── ModoAuto.java          # Generador de enfrentamientos aleatorios y escenarios
│
└── vista/                     # Interfaz Gráfica de Usuario (Paneles Swing)
    ├── VentanaPrincipal.java  # Contenedor JFrame único gobernado por CardLayout
    ├── MainMenu.java          # Panel de menú principal y diálogo modal de selección
    └── VentanaCombate.java    # Panel de la arena de combate por turnos y log visual
```

---

## 🚀 Despliegue del Entorno (Docker)

El entorno de base de datos se gestiona mediante el archivo `docker-compose.yml`.

### Levantamiento del entorno

```bash
docker compose up -d
```

* **MySQL:** Puerto `3306`
* **phpMyAdmin:** `http://localhost:8081` (Acceso web para gestión e importación del archivo `db.sql`)

---

## 📊 Modelo de Datos (Extensión de Entidades)

La entidad `Caballero` (y su correspondiente tabla en la base de datos) gestiona los siguientes atributos base:

* `id`: Identificador único (`INT`, `PK`)
* `nombre`: Nombre del caballero (`VARCHAR(50)`)
* `constelacion`: Constelación protectora, ej. Pegaso (`VARCHAR(50)`)
* `rango`: Jerarquía dentro del Santuario, ej. Bronce / Oro (`VARCHAR(30)`)
* `hp`: Puntos de vida máximos (`INT`)
* `pts_ataque`: Valor de ataque estándar (`INT`)
* `pts_especial`: Valor de daño de la técnica especial (`INT`)
* `nombre_ataque`: Nombre del ataque estándar (`VARCHAR(100)`)
* `tecnica_especial`: Nombre del ataque especial (`VARCHAR(100)`)

---

## 📋 Hitos de Desarrollo y Hoja de Ruta (Roadmap)

### 🟢 Fase 1: Backend, Persistencia y Lógica de Combate
- [x] Conexión JDBC (`ConexionBD`) y mapeo de la entidad `Caballero` desde MySQL mediante `CaballeroDAO`.
- [x] Carga centralizada del catálogo en memoria (`GestorPartida`).
- [x] Gestión de vida actual, turno a turno, cálculo de daño y resolución de combates (`CombateAuto` / `VentanaCombate`).
- [ ] Implementación completa del sistema de cargas de energía para habilitar la `tecnica_especial`.

### 🟢 Fase 2: Arquitectura GUI y Modos de Juego
- [x] **Migración a Ventana Única (`VentanaPrincipal`):** Sustitución de la consola por una interfaz Swing unificada mediante `CardLayout`.
- [x] **Desacoplamiento MVC:** Eliminación de dependencias gráficas en las capas de `logica` y `modelo`.
- [x] **Modo Aleatorio Automático:** Selección automatizada de combatientes y escenario mediante `ModoAuto.DatosSimulacion`.
- [x] **Modo Exhibición (Elección Manual):** Diálogo modal interactivo en `MainMenu` con renderizado optimizado (`ListCellRenderer`) mostrando nombre y constelación.
- [ ] **Modo 12 Templos:** Progresión secuencial a través de las doce casas del Santuario.

### 🟡 Fase 3: Mejoras Visuales en la Arena de Combate
- [x] **Consola/Log de Combate Visual:** Área de texto integrada en `VentanaCombate` para narrar los eventos de cada turno.
- [ ] **Barras de Vida Gráficas (`JProgressBar`):** Indicadores visuales dinámicos de HP para ambos combatientes.
- [ ] **Recursos Multimedia:** Renderizado de fondos icónicos del Santuario y sprites pixelados para los combatientes.
- [ ] **Transformaciones Dinámicas en Combate**: Mecánica avanzada para que determinados caballeros cambien de forma (avatar y estadísticas) al ejecutar su ataque especial.
- *Ejemplos planeados*: Seiya vistiendo temporalmente la Armadura de Oro de Sagitario o el anciano Dohko revelando su verdadera forma de caballero de oro de Libra. *(Requiere integración de nuevos sprites/avatares y ampliación de la lógica de turnos y estados).*

---

## ⚙️ Portabilidad y Ejecución del Proyecto

Este proyecto está diseñado para ser totalmente ejecutable de forma local y offline:

1. Clonar el repositorio.
2. Ejecutar `docker compose up -d` para levantar los contenedores de MySQL y phpMyAdmin.
3. Importar el archivo `db.sql` a través de phpMyAdmin (`http://localhost:8081`).
4. Abrir el proyecto en cualquier IDE compatible con Java 17+, asegurándose de vincular la librería `mysql-connector-j-8.4.0.jar` al *Classpath*.
5. Ejecutar **`Main.java`** para iniciar la aplicación gráfica.