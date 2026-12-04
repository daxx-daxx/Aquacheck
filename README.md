<p align="center">
  <img src="docs/img/logo.png" alt="Logo de AquaCheck" width="140">
</p>

<h1 align="center">AquaCheck</h1>

<p align="center">
  <b>Monitorización IoT de la calidad del agua</b><br>
  ESP32 con sensores de pH, turbidez y TDS + aplicación de escritorio en Java/JavaFX
</p>

---

Proyecto universitario de la asignatura **Proyecto de Ingeniería Informática II**, del Grado en Ingeniería Informática de la Universidad Europea de Madrid (curso 2024-2025).

## El problema

Saber si el agua de un grifo, un pozo o un río es potable suele requerir un análisis de laboratorio, que es lento y caro. Las soluciones profesionales de monitorización existen, pero son costosas y complejas para un particular o para una comunidad pequeña.

AquaCheck propone una alternativa **asequible y fácil de usar**: un dispositivo con sensores de bajo coste conectado a una aplicación que interpreta las lecturas y da un resultado claro: **aceptable** o **no aceptable**.

## Funcionalidades

- **Lectura de tres parámetros clave:** pH, turbidez y sólidos disueltos totales (TDS).
- **Evaluación de potabilidad:** las lecturas se comparan con umbrales de referencia (por ejemplo, pH entre 6,5 y 8,5) y la aplicación muestra el estado del agua con una escala propia.
- **Varias fuentes de agua** por usuario, con la posibilidad de crearlas, eliminarlas y gestionar quién puede verlas.
- **Tres roles de usuario:**

  | Rol | Qué puede hacer |
  |---|---|
  | **Visitante** | Ver un resumen de la calidad del agua de las fuentes a las que le han invitado. |
  | **Básico** | Gestionar sus sensores y fuentes, ver todos los datos, consultar el histórico e invitar a otros usuarios. |
  | **Técnico** | Supervisar y resolver los reportes e incidencias y dar soporte a los usuarios. |

- **Histórico de mediciones** para seguir la evolución de cada fuente.
- **Reportes de incidencias** sobre los sensores o la aplicación.
- **Chat de soporte en tiempo real** entre los usuarios básicos y el técnico, con hora en cada mensaje e indicador de mensajes no leídos.
- **Recuperación de contraseña por correo** y aviso por email al invitar a alguien a una fuente.

### Chat de soporte

<p align="center">
  <img src="docs/img/chat-tecnico.png" alt="Vista del técnico con los chats activos" width="420">
  &nbsp;
  <img src="docs/img/chat-soporte.png" alt="Chat de soporte del usuario" width="420">
</p>

A la izquierda, la vista del técnico con las conversaciones abiertas; el círculo azul marca los mensajes sin leer. A la derecha, el chat desde el lado del usuario.

## Arquitectura

```
┌──────────────────────────┐        ┌──────────────┐        ┌──────────────────────────┐
│  ESP32 + sensores        │        │              │        │  App de escritorio       │
│  · pH        (GPIO34)    │ ─────▶ │   MariaDB    │ ◀────▶ │  Java + JavaFX           │
│  · TDS       (GPIO35)    │        │              │        │  · roles y fuentes       │
│  · Turbidez  (GPIO36/32) │        └──────────────┘        │  · histórico y reportes  │
└──────────────────────────┘                                │  · chat de soporte       │
                                                            └──────────────────────────┘
```

Al principio los datos se guardaban en ficheros **JSON**. Después se migraron a una base de datos relacional **MariaDB/MySQL** para ganar integridad, rendimiento y escalabilidad.

### Detalles técnicos destacados

- **Programación concurrente.** El chat usa un hilo *daemon* (`startMessageListener()`) que consulta los mensajes nuevos cada 2 segundos y actualiza la interfaz con `Platform.runLater()`, de modo que la interfaz nunca se bloquea. La recuperación de contraseña también envía los correos en un hilo aparte.
- **Contraseñas cifradas.** Las contraseñas de los usuarios se guardan como hash con **jBCrypt**, nunca en texto plano.
- **Estructuras de datos eficientes.** En el chat, los usuarios se cargan en un `HashMap<Integer, User>` (`ChatListController.initializeManually()`) para buscarlos por ID de forma directa, sin recorrer listas.

## Diseño

### Casos de uso

<p align="center">
  <img src="docs/img/casos-de-uso.png" alt="Diagrama de casos de uso" width="650">
</p>

### Base de datos

**Modelo entidad-relación**

<p align="center">
  <img src="docs/img/entidad-relacion.png" alt="Diagrama entidad-relación" width="750">
</p>

**Modelo lógico**

<p align="center">
  <img src="docs/img/modelo-logico-bd.png" alt="Modelo lógico de la base de datos" width="600">
</p>

### Diagrama de clases

El diagrama completo está en [`docs/img/diagrama-clases.png`](docs/img/diagrama-clases.png). Es muy grande, así que conviene abrirlo y ampliarlo.

## Hardware

| Componente | Modelo | Rango | Conexión al ESP32 |
|---|---|---|---|
| Microcontrolador | ESP32 ESP-32S CP2102 (USB-C) | Dual-core 240 MHz, WiFi + Bluetooth | — |
| Sensor de pH | Electrodo BNC + módulo | 0–14 pH (±0,1) | Analógica → **GPIO34** |
| Sensor de TDS | TDS Meter V1.0 | 0–1000 ppm (±10 ppm) | Analógica → **GPIO35** |
| Sensor de turbidez | Módulo de turbidez para Arduino | 0–1000 NTU | Analógica → **GPIO36** · Digital → **GPIO32** |

Los sensores se alimentan desde el ESP32 (3,3 V / 5 V; el de turbidez a 5 V) y comparten GND. El coste aproximado de los sensores es de **60 €**.

## Tecnologías y herramientas

| Ámbito | Herramientas |
|---|---|
| Aplicación | Java 17, JavaFX 17, JFoenix, Maven, SceneBuilder, IntelliJ IDEA |
| Datos | MariaDB/MySQL (antes JSON con Gson), jBCrypt, JavaMail |
| Hardware | ESP32, Arduino, sensores de pH, TDS y turbidez |
| Gestión | Scrum (sprints, backlog, revisiones y retrospectivas), Trello, GitHub |

## Puesta en marcha

**Requisitos:** JDK 17, Maven (o IntelliJ IDEA, que ya lo incluye) y un servidor MariaDB o MySQL.

1. **Clona el repositorio**
   ```bash
   git clone https://github.com/daxx-daxx/aquacheck.git
   cd aquacheck/AquaCheck
   ```
2. **Base de datos:** crea una base de datos con las tablas del [modelo lógico](#base-de-datos) e indica la URL, el usuario y la contraseña en `src/main/java/com/gui/control/ConnectionDB.java`.
3. **Correo (opcional):** para la recuperación de contraseña y las invitaciones, configura una cuenta SMTP en `src/main/java/com/gui/control/JSonController.java`.
4. **Ejecuta la aplicación**
   ```bash
   mvn clean javafx:run
   ```
   También puedes abrir la carpeta `AquaCheck` en IntelliJ IDEA y ejecutar `com.gui.control.HelloApplication`.

El código del ESP32 no está incluido en este repositorio.

## Estado y mejoras futuras

- [x] Lectura de los tres sensores, evaluación de potabilidad, roles, histórico, reportes y chat de soporte.
- [x] Pruebas funcionales con agua de distintas procedencias.
- [ ] **Alertas automáticas** cuando un parámetro salga del rango seguro. Estaba prevista, pero no se llegó a implementar.

## Equipo

Proyecto desarrollado en equipo con Scrum:

- **Cochise Cabau Torres:** desarrollo.
- **David Cortizo Peña:** desarrollo.
- **Diego Alejandro Díaz Pierinelli:** desarrollo y Scrum Master.
- **Paula Egido:** Product Owner.

<!-- Añade aquí en 2-3 líneas qué partes hiciste tú (por ejemplo: integración del ESP32, base de datos MySQL, chat...). Es lo que más mira una empresa. -->

---

*Este repositorio es una copia del proyecto original, desarrollado en la organización de GitHub de la asignatura.*
