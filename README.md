# PixelVault — Club y Arriendo Gaming

Proyecto desarrollado para la Evaluación Final Transversal (EFT) de la asignatura DSY1102 Programación Orientada a Objetos, Duoc UC.

## 1. Descripción del proyecto

PixelVault es un sistema de escritorio destinado a la gestión de préstamos de videojuegos para jugadores registrados.

La aplicación permite administrar préstamos físicos y pases digitales, calcular automáticamente el costo de cada servicio, generar comprobantes digitales y gestionar el estado de los préstamos.

El sistema utiliza JavaFX para la interfaz gráfica y Oracle Database para la persistencia de la información, aplicando los principios de Programación Orientada a Objetos.

## 2. Integrantes

- Jonathan David Perera Lara.
- Jenniffer Antonia Alayo Azabache.

## 3. Tecnologías utilizadas

| Tecnología | Versión o descripción |
|---|---|
| Java | 21 |
| JavaFX | 21.0.6 |
| Apache Maven | 3.8.5 mediante Maven Wrapper |
| Oracle Database | Oracle XE |
| Oracle JDBC | ojdbc11 — 23.6.0.24.10 |
| FXML | Diseño de interfaces gráficas |
| CSS | Personalización de las vistas |
| IntelliJ IDEA | Entorno de desarrollo |
| SQL Developer | Administración de la base de datos |
| Git y GitHub | Control de versiones y trabajo colaborativo |

## 4. Requisitos funcionales

| Requisito | Descripción |
|---|---|
| RF1 | Registrar préstamos asociados a jugadores nuevos o existentes. |
| RF2 | Visualizar los préstamos en una tabla con sus datos principales y costo total. |
| RF3 | Buscar préstamos en tiempo real por código, videojuego, nickname o RUT. |
| RF4 | Editar préstamos existentes conservando su identificador. |
| RF5 | Eliminar préstamos previa confirmación del usuario. |
| RF6 | Habilitar los campos correspondientes a la modalidad seleccionada. |
| RF7 | Aplicar una hoja de estilos CSS propia. |
| RF8 | Almacenar y recuperar la información mediante Oracle Database. |

### Variantes asignadas

- **R2:** Un jugador puede mantener como máximo cuatro préstamos activos simultáneamente.
- **I2:** Las filas de la tabla se distinguen visualmente según el estado del préstamo.

## 5. Modelo orientado a objetos

### Clases principales

| Clase o interfaz | Responsabilidad |
|---|---|
| Jugador | Representa al jugador y valida sus datos personales ficticios y membresía. |
| PrestamoVideojuego | Clase abstracta que contiene los atributos y comportamientos comunes de los préstamos. |
| PrestamoFisico | Representa un préstamo físico con estado del disco y días de arriendo. |
| PaseDigital | Representa un acceso digital con región de cuenta y horas de acceso. |
| ComprobanteServicio | Define el contrato para generar comprobantes digitales. |

### Principios de Programación Orientada a Objetos

- **Encapsulamiento:** protección de atributos mediante modificadores de acceso y métodos de validación.
- **Abstracción:** utilización de la clase abstracta PrestamoVideojuego.
- **Herencia:** PrestamoFisico y PaseDigital heredan los atributos y comportamientos comunes.
- **Polimorfismo:** cada modalidad implementa su propia versión de calcularCostoTotal().
- **Interfaces:** definición de contratos mediante ComprobanteServicio, JugadorDAO y PrestamoDAO.
- **Colaboración entre objetos:** asociación de cada préstamo con un objeto Jugador.
- **Manejo de excepciones:** rechazo de datos inválidos y tratamiento de errores de persistencia.

## 6. Reglas de cálculo

Todos los valores monetarios se expresan en pesos chilenos (CLP).

### Préstamo físico

Costo total = tarifa base × días de arriendo + recargo por estado del disco.

| Estado del disco | Recargo |
|---|---:|
| SELLADO | $5.000 |
| COMO_NUEVO | $2.000 |
| USADO | $0 |

Los días de arriendo deben encontrarse entre 1 y 30.

### Pase digital

Costo total = tarifa base + ($500 × horas de acceso) + recargo regional.

| Región | Recargo |
|---|---:|
| CHILE | $0 |
| USA | $3.000 |
| EUROPA | $3.000 |

Las horas de acceso deben encontrarse entre 1 y 72.

Para ambas modalidades, la tarifa base debe encontrarse entre $3.000 y $30.000.

### Puntos de fidelidad

El sistema calcula los puntos obtenidos por cada préstamo en función de su costo total y el nivel de membresía del jugador mediante el método `calcularPuntosFidelidad()`.

Puntos base = costo total / 1.000 (división entera, sin redondear).

Puntos obtenidos = puntos base × multiplicador de membresía.

Por ejemplo, un préstamo de $13.500 genera 13 puntos base. Para un jugador PLATA, el resultado es 26 puntos.

| Membresía | Multiplicador |
|---|---:|
| BRONCE | ×1 |
| PLATA | ×2 |
| ORO | ×3 |

Los puntos obtenidos se muestran en el comprobante digital.

## 7. Arquitectura del sistema

El proyecto utiliza una arquitectura por capas que permite separar la interfaz gráfica, las reglas de negocio y la persistencia.

```text
JavaFX (View: FXML y CSS)
    ↓
Controller
    ↓
Repository
    ↓
DAO (interfaces, implementaciones Oracle y Mapper)
    ↓
DatabaseConnection
    ↓
Oracle Database
```

El diagrama representa el flujo principal de acceso a los datos. El modelo de dominio se utiliza en los controladores, Repository y DAO; no constituye una etapa posterior a Oracle. Los Repository también utilizan `DatabaseConnection` directamente para gestionar las transacciones.

### Responsabilidad de cada capa

| Capa | Responsabilidad |
|---|---|
| View | Definir la estructura y los estilos de la interfaz gráfica mediante FXML y CSS. |
| Controller | Gestionar eventos y operaciones de la interfaz gráfica. |
| Repository | Centralizar operaciones, reglas de negocio y transacciones. |
| DAO | Ejecutar consultas y operaciones sobre la base de datos. Incluye `JugadorMapper` y `PrestamoMapper`, que transforman los resultados SQL en objetos Java. |
| Database | Administrar la configuración y creación de conexiones JDBC mediante `DatabaseConnection`. |
| Model | Representar las entidades del dominio, sus atributos, validaciones y cálculos. Es utilizado por las demás capas de la aplicación. |

Los controladores utilizan los Repository para acceder a los datos, evitando ejecutar consultas SQL directamente desde la interfaz gráfica.

## 8. Estructura del proyecto

```text
Caso_PixelVault/
├── mere/
│   └── MERE_PixelVault.png
├── sql/
│   ├── 01_schema.sql
│   └── 02_datos.sql
├── src/
│   └── main/
│       ├── java/
│       │   ├── dev/jd06p/caso_pixelvault/
│       │   │   ├── controller/
│       │   │   ├── dao/
│       │   │   ├── database/
│       │   │   ├── model/
│       │   │   ├── repository/
│       │   │   ├── App.java
│       │   │   ├── Launcher.java
│       │   │   └── Navegador.java
│       │   └── module-info.java
│       └── resources/
│           ├── db.properties
│           └── dev/jd06p/caso_pixelvault/view/
├── .mvn/
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## 9. Modelo relacional

La base de datos está compuesta por dos tablas principales: JUGADOR y PRESTAMO.

### Modelo entidad-relación

![Modelo Entidad Relación de PixelVault](Caso_PixelVault/mere/MERE_PixelVault.png)

### Tabla JUGADOR

Almacena la información correspondiente a cada jugador registrado.

| Campo | Tipo de dato | Restricción |
|---|---|---|
| rut | VARCHAR2(10) | PK, NOT NULL |
| nickname | VARCHAR2(25) | UNIQUE, NOT NULL |
| correo | VARCHAR2(100) | NOT NULL |
| nivel_membresia | VARCHAR2(6) | NOT NULL, CHECK |

### Tabla PRESTAMO

Almacena los datos comunes y específicos de los préstamos físicos y digitales.

| Campo | Tipo de dato | Restricción |
|---|---|---|
| codigo | VARCHAR2(8) | PK, NOT NULL |
| tipo | VARCHAR2(10) | NOT NULL, CHECK |
| titulo_juego | VARCHAR2(100) | NOT NULL |
| plataforma | VARCHAR2(20) | NOT NULL, CHECK |
| clasificacion_edad | VARCHAR2(10) | NOT NULL, CHECK |
| tarifa_base | NUMBER(5) | NOT NULL, CHECK |
| estado | VARCHAR2(10) | NOT NULL, CHECK |
| estado_disco | VARCHAR2(10) | CHECK |
| dias_arriendo | NUMBER(2) | CHECK |
| region_cuenta | VARCHAR2(10) | CHECK |
| horas_acceso | NUMBER(2) | CHECK |
| jugador_rut | VARCHAR2(10) | FK, NOT NULL |

### Relación entre entidades

Existe una relación de uno a muchos (1:N) entre JUGADOR y PRESTAMO.

- Un jugador puede tener cero o múltiples préstamos asociados.
- Cada préstamo debe pertenecer a un único jugador.
- La clave foránea jugador_rut referencia la clave primaria rut de JUGADOR.

Esta relación garantiza la integridad referencial y evita la existencia de préstamos asociados a jugadores inexistentes.

## 10. Normalización del modelo relacional

El modelo relacional fue diseñado considerando las dependencias funcionales del caso de negocio y los principios de normalización hasta tercera forma normal.

### Primera Forma Normal (1FN)

Las tablas cumplen con la primera forma normal porque:

- Cada atributo almacena un valor atómico.
- No existen grupos repetitivos ni listas de valores dentro de una columna.
- Cada registro se identifica mediante una clave primaria.
- Los múltiples préstamos de un jugador se representan mediante registros independientes en PRESTAMO.

### Segunda Forma Normal (2FN)

Las tablas cumplen con la segunda forma normal porque se encuentran en 1FN y todos los atributos no clave dependen completamente de las claves candidatas correspondientes.

La tabla JUGADOR utiliza rut como clave primaria y nickname como clave candidata alternativa.

La tabla PRESTAMO utiliza codigo como clave primaria.

Debido a que las claves candidatas están compuestas por un único atributo, no existen dependencias parciales respecto de ellas.

### Tercera Forma Normal (3FN)

Las dependencias funcionales principales consideradas son:

```text
JUGADOR:

rut → nickname, correo, nivel_membresia

nickname → rut, correo, nivel_membresia

PRESTAMO:

codigo → tipo, titulo_juego, plataforma,
         clasificacion_edad, tarifa_base, estado,
         estado_disco, dias_arriendo, region_cuenta,
         horas_acceso, jugador_rut
```

Los datos del jugador se almacenan exclusivamente en JUGADOR y no se duplican en PRESTAMO.

La tabla PRESTAMO almacena únicamente la referencia al jugador mediante jugador_rut.

El costo total y los puntos obtenidos no se almacenan como columnas, sino que se calculan mediante los métodos del modelo Java.

El título, la plataforma, la clasificación y la tarifa representan las condiciones particulares de cada préstamo. El sistema no contempla un catálogo independiente de videojuegos ni establece que el título determine necesariamente los demás atributos.

Por lo tanto, bajo las dependencias funcionales definidas para el alcance del sistema, no se identifican dependencias transitivas entre atributos no clave que requieran una descomposición adicional.

### Persistencia de la herencia

Para representar la herencia de PrestamoVideojuego en Oracle se utiliza una estrategia de tabla única, conocida como Single Table Inheritance.

La columna tipo identifica si el registro corresponde a un préstamo físico o digital.

Los atributos específicos de cada modalidad se almacenan de la siguiente manera:

| Atributo | FISICO | DIGITAL |
|---|---|---|
| estado_disco | Obligatorio | NULL |
| dias_arriendo | Obligatorio | NULL |
| region_cuenta | NULL | Obligatorio |
| horas_acceso | NULL | Obligatorio |

La restricción chk_prestamo_coherencia garantiza que únicamente se almacenen los atributos correspondientes a la modalidad del préstamo.

Esta estrategia permite mantener una estructura sencilla, facilita las consultas y conserva la representación polimórfica del modelo orientado a objetos mediante los Mapper.

## 11. Integridad de los datos

El esquema Oracle utiliza las siguientes restricciones:

- PRIMARY KEY: identificación única de jugadores y préstamos.
- FOREIGN KEY: integridad referencial entre JUGADOR y PRESTAMO.
- UNIQUE: evitar nicknames duplicados.
- NOT NULL: garantizar la presencia de atributos obligatorios.
- CHECK: validar estados, modalidades, rangos numéricos y valores permitidos.

Los identificadores de préstamos se generan mediante la secuencia seq_prestamo, utilizando el formato JUE-NNNN.

La secuencia admite valores entre 1 y 9999 y no se reinicia automáticamente al alcanzar su límite.

## 12. Regla de negocio R2

Un jugador puede mantener como máximo cuatro préstamos activos simultáneamente.

Se consideran activos los préstamos en los estados:

- RESERVADO.
- EN_USO.

Los préstamos FINALIZADOS no consumen cupos activos.

La validación se realiza en PrestamoRepository tanto durante el registro como durante las actualizaciones que puedan incrementar la cantidad de préstamos activos de un jugador.

Cuando se alcanza el límite, la operación se rechaza y la interfaz gráfica informa al usuario el motivo.

### Protección concurrente

Para evitar que operaciones simultáneas superen el límite establecido por R2, se utilizan transacciones JDBC y bloqueos de filas en Oracle mediante:

```sql
SELECT rut
FROM jugador
WHERE rut = ?
FOR UPDATE WAIT 5;
```

La cláusula `WAIT 5` establece un tiempo de espera de hasta cinco segundos para obtener el bloqueo de la fila. Si no se consigue dentro de ese plazo, Oracle genera un error y el Repository gestiona la excepción.

En `PrestamoRepository`, los métodos `insertar()` y `actualizar()` obtienen una conexión JDBC y desactivan la confirmación automática mediante `con.setAutoCommit(false)`.

Durante el registro de un préstamo con jugador existente, se utiliza la misma conexión (`con`) para:

1. Bloquear al jugador mediante `jugadorDAO.bloquearPorRut(rut, con)`.
2. Consultar la cantidad de préstamos activos mediante `dao.contarPrestamosActivos(rut, con)`, cuando el préstamo es activo.
3. Registrar el préstamo mediante `dao.insertar(prestamo, con)`, si se cumple R2.

Durante la actualización, también se utiliza esa conexión para bloquear el préstamo mediante `dao.bloquearPorCodigo(codigo, con)`, consultar sus datos originales mediante `dao.buscarPorCodigo(codigo, con)`, bloquear al jugador de destino, comprobar R2 cuando corresponda y ejecutar `dao.actualizar(prestamo, con)`.

Los métodos sobrecargados de los DAO que reciben `Connection con` utilizan la conexión proporcionada por el Repository sin abrir ni cerrar otra conexión ni confirmar la transacción por su cuenta.

El Repository ejecuta `con.commit()` cuando la operación es satisfactoria o `con.rollback()` cuando falla o se rechaza dentro de la transacción.

Las comprobaciones preliminares de duplicados y la generación del identificador pueden utilizar conexiones independientes, ya que no forman parte de la sección transaccional protegida por los bloqueos. Las restricciones de unicidad de Oracle también protegen contra inserciones duplicadas.

Esta protección se aplica a las operaciones gestionadas mediante PrestamoRepository; no impone R2 a las escrituras SQL realizadas directamente fuera de la aplicación.

### Registro transaccional de jugadores nuevos

El método `insertarConJugadorNuevo()` permite registrar un jugador y su primer préstamo dentro de una misma transacción.

Después de comprobar posibles duplicados, el Repository obtiene una conexión JDBC, desactiva la confirmación automática y ejecuta `jugadorDAO.insertar(jugador, con)` y `dao.insertar(prestamo, con)` utilizando la misma conexión.

Si ambas inserciones se completan correctamente, ejecuta `con.commit()`. Si alguna falla, ejecuta `con.rollback()` para evitar registros parciales.

## 13. Requisito de interfaz I2

Las filas de la tabla principal utilizan estilos CSS diferenciados según el estado del préstamo.

| Estado | Color |
|---|---|
| RESERVADO | Amarillo |
| EN_USO | Verde |
| FINALIZADO | Gris |

Los estilos se actualizan según el estado de cada registro y permiten identificar visualmente la situación de los préstamos.

## 14. Requisitos de instalación

Antes de ejecutar el proyecto, se requiere:

- JDK 21 o una versión compatible posterior.
- Oracle Database XE en ejecución.
- SQL Developer o una herramienta equivalente.
- IntelliJ IDEA u otro entorno compatible con Maven.
- Conexión a Internet para descargar las dependencias de Maven durante la primera compilación.

El proyecto incluye Maven Wrapper, por lo que no es necesario instalar Maven de manera independiente.

## 15. Configuración de Oracle Database

### Crear el usuario de base de datos

Conectarse a Oracle mediante un usuario administrador autorizado, utilizando el servicio XEPDB1.

Ejecutar las siguientes instrucciones, reemplazando CONTRASENA_SEGURA por una contraseña propia:

```sql
CREATE USER PIXELVAULT
IDENTIFIED BY "CONTRASENA_SEGURA"
DEFAULT TABLESPACE USERS
TEMPORARY TABLESPACE TEMP;

GRANT CREATE SESSION,
      CREATE TABLE,
      CREATE SEQUENCE
TO PIXELVAULT;

ALTER USER PIXELVAULT
QUOTA 50M ON USERS;
```

Si el usuario ya existe, no es necesario crearlo nuevamente.

### Configurar la conexión en SQL Developer

| Parámetro | Valor |
|---|---|
| Usuario | PIXELVAULT |
| Contraseña | Contraseña definida localmente |
| Host | localhost |
| Puerto | 1521 |
| Nombre del servicio | XEPDB1 |

### Crear el esquema

Conectarse mediante el usuario PIXELVAULT y ejecutar los siguientes scripts en orden:

1. [01_schema.sql](Caso_PixelVault/sql/01_schema.sql)
2. [02_datos.sql](Caso_PixelVault/sql/02_datos.sql)

El primer script crea las tablas, restricciones y secuencia.

El segundo incorpora datos ficticios para realizar pruebas de funcionamiento.

Los scripts están destinados a una instalación inicial sobre un esquema vacío. No deben ejecutarse nuevamente sobre una base de datos ya inicializada sin revisar previamente su contenido.

## 16. Configuración de la conexión JDBC

El archivo de configuración se encuentra en:

```text
Caso_PixelVault/src/main/resources/db.properties
```

Su configuración predeterminada es:

```properties
db.url=jdbc:oracle:thin:@localhost:1521/XEPDB1
db.usuario=PIXELVAULT
db.clave=
```

Por seguridad, la contraseña no se almacena en el repositorio.

La clase DatabaseConnection permite utilizar las siguientes variables de entorno:

| Variable | Descripción |
|---|---|
| PIXELVAULT_DB_URL | URL de conexión JDBC. |
| PIXELVAULT_DB_USUARIO | Usuario de Oracle. |
| PIXELVAULT_DB_CLAVE | Contraseña de Oracle. |

Las variables de entorno tienen prioridad sobre los valores de db.properties.

Si se utiliza la configuración predeterminada, únicamente es necesario establecer PIXELVAULT_DB_CLAVE.

## 17. Compilación y ejecución

### Clonar el repositorio

```powershell
git clone https://github.com/jd06p/DSY1102_EFT_Club_y_Arriendo_Gaming_PixelVault.git

cd DSY1102_EFT_Club_y_Arriendo_Gaming_PixelVault/Caso_PixelVault
```

### Ejecutar mediante IntelliJ IDEA

1. Abrir la carpeta Caso_PixelVault como proyecto Maven.
2. Configurar un JDK compatible con Java 21.
3. Esperar la descarga de las dependencias.
4. Abrir Run > Edit Configurations.
5. Seleccionar o crear la configuración de ejecución de Launcher.
6. Agregar PIXELVAULT_DB_CLAVE en Environment variables.
7. Ejecutar Launcher.java.

No se debe guardar ni publicar la contraseña de Oracle en GitHub.

## 18. Pruebas realizadas

### Pruebas transaccionales

| Prueba | Resultado |
|---|---|
| Registro conjunto de jugador y préstamo mediante COMMIT | Satisfactorio |
| ROLLBACK ante un fallo simulado durante la segunda inserción | Satisfactorio |
| Conservación de la integridad de los registros | Satisfactorio |

### Pruebas de concurrencia

| ID | Escenario | Resultado |
|---|---|---|
| P01 | Dos inserciones concurrentes | Satisfactorio |
| P02 | Dos actualizaciones concurrentes | Satisfactorio |
| P03 | Inserción y actualización simultáneas | Satisfactorio |
| P04 | Editar un préstamo con cuatro préstamos activos | Satisfactorio |
| P05 | Finalizar un préstamo y liberar un cupo | Satisfactorio |
| P06 | Registrar un préstamo utilizando el cupo liberado | Satisfactorio |
| P07 | Timeout del bloqueo del jugador | Satisfactorio |
| P08 | Timeout del bloqueo del préstamo | Satisfactorio |

### Pruebas finales de persistencia

| ID | Escenario | Resultado |
|---|---|---|
| PF01 | Registro con jugador existente | Satisfactorio |
| PF02 | Registro con jugador nuevo | Satisfactorio |
| PF03 | Cierre y reinicio de la aplicación | Satisfactorio |
| PF04 | Recuperación de registros almacenados | Satisfactorio |
| PF05 | Edición persistente | Satisfactorio |
| PF06 | Eliminación persistente | Satisfactorio |
| PF07 | Validación de R2 desde JavaFX | Satisfactorio |
| PF08 | Consistencia entre JavaFX y Oracle | Satisfactorio |

Las pruebas fueron realizadas mediante clases temporales de comprobación, SQL Developer y la interfaz gráfica de la aplicación.

Las evidencias y revisiones se gestionan mediante los issues y Pull Requests del repositorio.

## 19. Metodología de trabajo

El desarrollo se realizó de manera colaborativa mediante Git y GitHub, utilizando:

- Issues y sub-issues para organizar los requisitos.
- Ramas independientes para cada funcionalidad.
- Commits descriptivos.
- Pull Requests para integrar los cambios.
- Revisión de código entre los integrantes.
- Pruebas antes de incorporar modificaciones a la rama main.

## 20. Repositorio

[Repositorio GitHub — PixelVault](https://github.com/jd06p/DSY1102_EFT_Club_y_Arriendo_Gaming_PixelVault)

Proyecto académico desarrollado con fines educativos y utilizando datos ficticios.
