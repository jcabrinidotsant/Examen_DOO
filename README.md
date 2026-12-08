# ArteMuro

**Sistema de gestión de servicio de decoración mural**

Aplicación de escritorio en JavaFX para registrar, consultar, buscar, editar y eliminar solicitudes de decoración mural de tipo **Pintura** y **Vinilo**, calcular su valor en pesos chilenos y conservar la información en una base de datos relacional.

![Java](https://img.shields.io/badge/Java-21-orange)
![JavaFX](https://img.shields.io/badge/JavaFX-MVC-blue)
![Maven](https://img.shields.io/badge/Maven-build-red)
![MySQL](https://img.shields.io/badge/MySQL-JDBC-informational)

> Proyecto académico de **DSY1102 – Programación Orientada a Objetos** (Evaluación Final Transversal).
> Todos los datos son ficticios y la aplicación no usa servicios externos.
>
> **Estado: Finalizado.** Este README esta finalizado, funcionalidades implementadas, pruebas listas y cierre.

## Contexto del problema

ArteMuro es un servicio de decoración mural que registra solicitudes de tipo **Pintura** y **Vinilo**. Actualmente utiliza planillas, lo que provoca códigos duplicados, errores de cobro y dificultades de seguimiento.

La aplicación busca reemplazar las planillas y permitir:

- registrar solicitudes asociadas a un cliente, con códigos únicos (`MUR-XXXX`);
- calcular automáticamente el valor de cada solicitud según su tipo y características;
- listar, buscar en tiempo real, editar y eliminar solicitudes;
- visualizar indicadores permanentes de cantidad total de solicitudes y suma de sus valores;
- conservar la información en una base de datos relacional (MySQL).

## Equipo

| Integrante | Usuario de GitHub | Áreas principales |
|---|---|---|
| *Javier Cabrini* | [@jcabrinidotsant](https://github.com/jcabrinidotsant) | Modelo OOP, logica de negocios y vistas + pruebas |
| *Felipe Benavente* | [@Pipe-xd](https://github.com/Pipe-xd) | Base de datos, diagrama y pruebas |

- **Sección:** *005D*
- **Docente:** *Arturo Vargas*
- **Variantes asignadas:** `R2` y `I4`

## Estado del proyecto

**Fase actual:** Pruebas y cierre.

**Funcionalidades obligatorias y variantes**

- [x] RF1 – Registrar solicitud en una vista secundaria (cliente existente o nuevo)
- [x] RF2 – Listar solicitudes en `TableView` respaldado por `ObservableList`
- [x] RF3 – Búsqueda en tiempo real por código o nombre del cliente
- [x] RF4 – Editar solicitud con formulario precargado y código bloqueado
- [x] RF5 – Eliminar solicitud con confirmación
- [x] RF6 – Habilitar solo los campos propios del tipo de solicitud elegido (`Pintura` o `Vinilo`)
- [x] RF7 – Hoja CSS propia aplicada a todas las vistas
- [x] RF8 – Persistencia exclusiva en MySQL
- [x] **R2** – Máximo 5 solicitudes por cliente (contando todos los estados)
- [x] **I4** – Mostrar permanentemente cantidad total de solicitudes y suma de sus valores, actualizadas tras cada operación

**Modelo y base de datos**

- [x] Diseño inicial (borrador) de clases y modelo de datos
- [x] Clases del modelo con atributos privados tipados, constructores y getters/setters
- [x] Script SQL (tablas, restricciones y datos ficticios) en `database/`
- [x] MER normalizado (3FN) como archivo de imagen o PDF en `database/`, coherente con el script

**Cierre**

- [x] Pruebas manuales completas (incluyendo casos de prueba y validaciones)
- [ ] Entrega en AVA (ZIP con `.git` + URL del repositorio)

## Reglas de negocio

### Tipos de solicitud y cálculo del valor

`OrdenDecoracion` es la clase abstracta con los atributos comunes: código, descripción, cantidad de sectores, estado y referencia al `Cliente`. Cada subtipo agrega dos atributos propios y redefine `calcularValor()`. Ambos implementan la interfaz de negocio `Resumible` (`obtenerResumen()`).

| Tipo | Atributos propios | Valor (CLP) |
|---|---|---|
| `Pintura` | metros cuadrados (1–500), superficie (`lisa` / `rugosa`) | sectores × metros cuadrados × tarifa (lisa $50 · rugosa $150) |
| `Vinilo` | material (`papel` / `PVC`), acabado (`mate` / `brillante`) | sectores × (tarifa por material + recargo por acabado); papel $2.000 · PVC $3.500 · mate $0 · brillante $500 |

Casos de prueba de referencia:

| Código | Datos | Valor esperado |
|---|---|---|
| MUR-0001 | Pintura, 2 sectores, 10 m², rugosa | $3.000 |
| MUR-0002 | Vinilo, 3 sectores, PVC, brillante | $12.000 |

### Cliente y solicitudes

- **Cliente:** código único `ENT-0001`; nombre y correo ficticios obligatorios, con correo de formato válido.
- Un cliente puede tener cero o muchas solicitudes; cada solicitud pertenece a exactamente un cliente.
- **Variante R2:** máximo 5 solicitudes por cliente, contando todos los estados; el exceso se rechaza con un mensaje descriptivo.
- **Código de solicitud:** formato `MUR-XXXX` (ej. `MUR-0001`), único entre ambos tipos e inmutable después del registro.
- **Estados:** `Pendiente` → `En proceso` → `Finalizada`; toda solicitud nueva inicia en `Pendiente`.
- **Validaciones:** descripción y datos del cliente no vacíos; cantidad de sectores entre 1 y 100; rangos y opciones válidas según el tipo; código válido y no duplicado; cliente existente o registrado durante el ingreso. Los errores se rechazan con mensajes descriptivos y se capturan con excepciones específicas.

## Diseño inicial

Este diseño es un borrador y puede cambiar durante el desarrollo.

### Arquitectura

El proyecto sigue el patrón Modelo-Vista-Controlador y accede a los datos mediante DAO/Repository. El controlador solo conoce al Repository, el Repository depende de la interfaz DAO y el SQL vive únicamente en el DAO concreto.

```mermaid
flowchart LR
    U[Usuario] -->|Evento de la interfaz| V["Vista (FXML + CSS)"]
    V -->|"@FXML / eventos"| C[Controlador]
    C -->|Solicita operación| R[Repository]
    R -->|Usa el contrato| I[Interfaz DAO]
    D["DAO concreto (JDBC)"] -.->|implementa| I
    D -->|PreparedStatement| DB[("MySQL")]
    DB -->|"ResultSet / filas"| D
    D -->|Objetos del modelo| R
    R -->|Resultado| C
    C -->|Refresca| O[ObservableList]
    O -->|Actualización automática| V
```

### Modelo de clases

```mermaid
classDiagram
    class Resumible {
        <<interface>>
        +obtenerResumen() String
    }

    class Cliente {
        -String codigo
        -String nombre
        -String correo
        +getCodigo() String
        +getNombre() String
        +getCorreo() String
    }

    class OrdenDecoracion {
        <<abstract>>
        -String codigo
        -String descripcion
        -int cantidadSectores
        -String estado
        -Cliente cliente
        +calcularValor()* int
    }

    class Pintura {
        -int metrosCuadrados
        -String superficie
        +calcularValor() int
        +obtenerResumen() String
    }

    class Vinilo {
        -String material
        -String acabado
        +calcularValor() int
        +obtenerResumen() String
    }

    OrdenDecoracion "0..*" --> "1" Cliente : pertenece a
    OrdenDecoracion <|-- Pintura
    OrdenDecoracion <|-- Vinilo
    Resumible <|.. Pintura
    Resumible <|.. Vinilo
```

El diagrama es simplificado: omite constructores y métodos de acceso (`Cliente` muestra solo sus getters a modo de ejemplo). En el código, todas las clases del modelo tienen atributos privados tipados, constructores y getters/setters.

### Modelo de datos

Objetivos del diseño de persistencia:

- esquema normalizado hasta tercera forma normal, sin redundancias ni pérdida de los atributos específicos de cada subtipo;
- operaciones CRUD con `PreparedStatement` y parámetros tipados, verificando las filas afectadas;
- liberación de `Connection`, `PreparedStatement` y `ResultSet` con `try-with-resources`;
- escrituras que afectan más de una tabla dentro de una transacción (`commit` / `rollback`).

```mermaid
erDiagram
    CLIENTE ||--o{ ORDEN_DECORACION : solicita
    ORDEN_DECORACION ||--o| PINTURA : especializa
    ORDEN_DECORACION ||--o| VINILO : especializa

    CLIENTE {
        varchar codigo PK "ENT-XXXX (UNIQUE)"
        varchar nombre "NOT NULL"
        varchar correo "NOT NULL"
    }

    ORDEN_DECORACION {
        varchar codigo PK "MUR-XXXX (UNIQUE)"
        varchar tipo "PINTURA / VINILO"
        varchar descripcion "NOT NULL"
        int cantidad_sectores "CHECK 1..100"
        varchar estado "Pendiente / En proceso / Finalizada"
        varchar cliente_codigo FK "NOT NULL"
    }

    PINTURA {
        varchar orden_codigo PK, FK
        int metros_cuadrados "CHECK 1..500"
        varchar superficie "lisa / rugosa"
    }

    VINILO {
        varchar orden_codigo PK, FK
        varchar material "papel / PVC"
        varchar acabado "mate / brillante"
    }
```

El diagrama anterior es un borrador de ejemplo: el MER normalizado que se entregará es un archivo de imagen o PDF en `database/` (por ejemplo `Diagrama_mer_actualizado'
`), que debe coincidir tabla por tabla con `script_artemuro.sql`; este diagrama se actualizará cuando el diseño final esté cerrado.

### Pendientes de diseño

- Garantizar la consistencia entre `tipo` y la tabla hija correspondiente (por ejemplo, FK compuesta y `CHECK`, o prescindir de `tipo`).
- Definir las restricciones `CHECK` de estado, superficie, material y acabado en el script SQL.

## Estructura planificada del repositorio

```
ArteMuro/
├── database/
│   ├── script_artemuro.sql            # creación de tablas y restricciones + datos ficticios
│   └── MER_ArteMuro.png               # modelo entidad-relación (se agrega al cerrar el diseño)
├── src/
│   └── main/
│       ├── java/com/artemuro/
│       │   ├── MainApp.java           # punto de entrada JavaFX
│       │   ├── model/                 # Cliente, OrdenDecoracion, Pintura, Vinilo, Resumible
│       │   ├── exception/             # excepciones específicas de dominio y persistencia
│       │   ├── dao/                   # interfaces DAO, implementaciones JDBC y ConexionBD
│       │   ├── repository/            # acceso centralizado a datos y reglas (incluida R2)
│       │   └── controller/            # controladores FXML
│       └── resources/com/artemuro/
│           ├── view/                  # vistas .fxml (Scene Builder)
│           └── css/                   # hoja de estilos propia (RF7)
├── .gitignore
├── pom.xml
└── README.md
```

## Cómo ejecutar

### Requisitos

- JDK 21
- Maven
- MySQL
- IntelliJ IDEA y Scene Builder

### Instalación y ejecución

Se completará cuando exista la primera versión ejecutable: clonar el repositorio, crear la base de datos ejecutando el script de `database/`, configurar las credenciales en la clase de conexión y ejecutar con Maven.

## Trabajo con Git

- `main` se mantiene estable; cada funcionalidad se desarrolla en una rama propia (por ejemplo, `feature/modelo`) y se integra mediante Pull Request revisado por la otra persona del equipo.
- Se registran commits descriptivos distribuidos durante el periodo de desarrollo, con aportes de ambos integrantes desde sus propias cuentas de GitHub.

## Créditos

Proyecto desarrollado por Javier Cabrini y Felipe Benavente para la asignatura **DSY1102 – Programación Orientada a Objetos** (Evaluación Final Transversal).
