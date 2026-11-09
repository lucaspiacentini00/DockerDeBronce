# ⚔️ Saint Seiya: Tactical Turn-Based Combat

Un sistema de combate interactivo por turnos desarrollado en Java, respaldado por una base de datos MySQL desplegada mediante contenedores Docker y administrada con phpMyAdmin.

## 🛠️ Arquitectura y Tecnologías

* **Lenguaje:** Java 17+ (Orientación a Objetos, Patrón DAO, Lógica de Dominio)

* **Base de Datos:** MySQL 8.0

* **Conector BD:** `mysql-connector-j-8.4.0.jar`

* **Infraestructura:** Docker & Docker Compose

* **Administración BD:** phpMyAdmin (Puerto `8081`)

* **Desarrollo:** IDE agnóstico (IntelliJ IDEA / Visual Studio Code)

## 🚀 Despliegue del Entorno (Docker)

El entorno de base de datos se gestiona mediante el archivo `docker-compose.yml`.

### Levantamiento del entorno

```
docker compose up -d

```

* **MySQL:** Puerto `3306`

* **phpMyAdmin:** `http://localhost:8081` (Acceso web para gestión e importación del archivo `db.sql`)

## 📊 Modelo de Datos (Extensión de Entidades)

La entidad `Caballero` (y su correspondiente tabla en la base de datos) gestiona los siguientes atributos base:

* `id`: Identificador único (INT, PK)

* `nombre`: Nombre del caballero (VARCHAR50)\
  `constelacion`: Pegaso (VARCHAR50)

* `rango`: Bronce / Oro (VARCHAR30)

* `hp`: Puntos de vida máximos (INT)

* `pts_ataque`: Valor de ataque estándar (INT)

* `pts_especial`: Valor de daño de la técnica especial (INT)

* `nombre_ataque`: Nombre del ataque estándar (VARCHAR100)

* `tecnica_especial`: Nombre del ataque especial (VARCHAR100)

## 📋 Hitos de Desarrollo y Hoja de Ruta (Roadmap)

### 🔴 Fase 1: Lógica del Sistema de Combate (Backend)

* \[x\] Conexión y mapeo de la entidad `Caballero` desde la BD MySQL.

* \[ \] Implementación de atributos de combate temporales en la instancia (`vidaActual`, `cargasEspecial`).

* \[ \] Mecánica de Ataque Especial:

  * Sistema de carga por turnos (acumulador de ataques estándar).

  * Habilitación y ejecución del `atk_especial` al alcanzar el umbral necesario.

* \[ \] Métodos de control de estado: `recibirDaño(int daño)`, `estaVivo()`, `cargarEspecial()`.

* \[ \] Motor de combate (`CombatManager`): Bucle principal por turnos, orden de acción y resolución de daño.

### 🟡 Fase 2: Modos de Juego (Flujo del Sistema)

* \[ \] **Menú Principal (CLI / GUI):**

  * **Modo Aleatorio:** Selección automatizada de Caballero 1, Caballero 2 y escenario mediante IDs aleatorios. Resolución/simulación de la pelea.

  * **Modo Exhibición:** Selección manual de combatientes y del escenario de batalla a partir de la lista disponible.

### 🟢 Fase 3: Interfaz Gráfica de Usuario (GUI)

* \[ \] Diseño de la ventana de combate basada en 3 elementos principales:

  1. **Fondo de Escenario:** Renderizado de 1 de los 7 fondos icónicos del universo Saint Seiya (Coliseo, 12 Casas, Hades, etc.).

  2. **Sprites Combatientes:** Renderizado de PNGs pixelados para `Caballero 1` (izquierda) y `Caballero 2` (derecha).

  3. **Consola/Log de Combate:** Área inferior de texto destinada a transmitir la salida de eventos y mensajes del sistema (reemplazo de `System.out.println`).

* \[ \] Pantalla de Selección de Escenario y Combatientes en Modo Exhibición (utilizando mosaicos/reuniones de imágenes JPG de selector).

## ⚙️ Portabilidad del Proyecto

Este proyecto está diseñado para ser totalmente ejecutable de forma local y offline:

1. Clonar el repositorio.

2. Ejecutar `docker compose up -d`.

3. Importar el archivo `db.sql` a través de phpMyAdmin (`localhost:8081`).

4. Compilar y ejecutar la aplicación Java desde cualquier IDE vinculando el conector MySQL.
