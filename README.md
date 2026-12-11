# TecnoRescate_Grupo7

Aplicación de escritorio para gestionar solicitudes de recuperación digital del servicio ficticio TecnoRescate.

**Asignatura:** DSY1102 Programación Orientada a Objetos - Duoc UC
**Evaluación:** Examen Final Transversal (EFT)
**Integrante:** Camila Irruarrizaga
**Repositorio:** https://github.com/CamilaAgnes/Examen_Transversal_DOO_008D_CI_GP

## Contexto del caso

TecnoRescate registra solicitudes de tipo RecuperacionDisco y RecuperacionMemoria. Antes usaba planillas, lo que provocaba códigos duplicados, errores de cobro y dificultades de seguimiento. Esta aplicación permite gestionar las solicitudes, calcular su valor automáticamente y conservar los datos en una base de datos relacional.

## Tecnologías

- Java 21 (Eclipse Temurin 21)
- JavaFX 21 con FXML y Scene Builder
- Maven
- MySQL (XAMPP) con JDBC (mysql-connector-j)
- IntelliJ IDEA

## Requisitos para ejecutar

1. Tener instalado JDK 21 (Eclipse Temurin 21).
2. Tener XAMPP con MySQL iniciado.
3. Ejecutar el script `database/tecnorescate.sql` en phpMyAdmin (pestaña SQL).
4. Abrir el proyecto en IntelliJ IDEA y cargar las dependencias de Maven.
5. Ejecutar la clase `Launcher`.

La conexión usa el usuario `root` sin contraseña (configuración por defecto de XAMPP). Se puede cambiar en `dao/ConexionBD.java`.

## Estructura del proyecto

```
src/main/java/cl/duoc/tecnorescate_grupo7
├── Launcher.java
├── TecnoRescateApplication.java
├── model
│   ├── OrdenRecuperacion.java
│   ├── RecuperacionDisco.java
│   ├── RecuperacionMemoria.java
│   ├── Solicitante.java
│   └── Resumible.java
├── controller
│   ├── TecnoRescateController.java
│   └── FormularioController.java
├── repository
│   └── TecnoRescateRepository.java
├── dao
│   ├── ConexionBD.java
│   ├── OrdenRecuperacionDAO.java
│   ├── OrdenRecuperacionMySQLDAO.java
│   ├── SolicitanteDAO.java
│   └── SolicitanteMySQLDAO.java
└── exception
    └── PersistenciaException.java

src/main/resources/cl/duoc/tecnorescate_grupo7
├── TecnoRescateVista.fxml
├── FormularioVista.fxml
└── estilos.css

database
├── tecnorescate.sql
└── MER_TECNORESCATE_php.png
```

## Arquitectura

La aplicación sigue el patrón MVC y el patrón DAO/Repository:

Vista (FXML) -> Controlador -> Repository -> Interfaz DAO -> DAO MySQL -> ConexionBD -> MySQL

- **Modelo:** clases del negocio con validaciones y cálculo del valor.
- **Vista:** archivos FXML con hoja de estilos CSS.
- **Controlador:** maneja los eventos de la interfaz y se comunica solo con el Repository.
- **Repository:** centraliza las operaciones y las reglas de negocio.
- **DAO:** acceso a la base de datos con sentencias PreparedStatement.

## Funcionalidades

- Registrar solicitudes en una vista secundaria, con solicitante existente o nuevo.
- Listar las solicitudes en una tabla con código, tipo, solicitante, estado y valor.
- Buscar en tiempo real por código o nombre del solicitante.
- Editar una solicitud con el formulario precargado y el código bloqueado.
- Eliminar una solicitud con confirmación.
- Habilitar solo los campos del tipo de recuperación seleccionado.
- Guardar todos los datos en MySQL.

## Cálculo del valor

- **RecuperacionDisco:** cantidad de equipos x gigabytes x tarifa ($50 normal, $150 urgente).
- **RecuperacionMemoria:** cantidad de equipos x (tarifa del medio + recargo de entrega). USB $2.000, SD $3.500, digital $0, copia física $500.

## Variantes asignadas

- **R2:** máximo 5 solicitudes por solicitante, contando todos los estados.
- **I3:** selector Todos / RecuperacionDisco / RecuperacionMemoria combinado con la búsqueda.

## Base de datos

Modelo normalizado con cinco tablas:

- `tipo_recuperacion`: catálogo de tipos.
- `solicitante`: entidad relacionada.
- `orden_recuperacion`: datos comunes de cada solicitud.
- `recuperacion_disco` y `recuperacion_memoria`: datos propios de cada subtipo.
K