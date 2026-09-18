# Documento de Decisiones de Diseño y Arquitectura
## Sistema de Gestión Veterinaria - POO I (Trabajo Integrador Final)

---

### 1. Clases Definidas y Justificación

El modelo de dominio se estructuró a partir de las entidades del mundo real de una clínica veterinaria, respetando el principio de diseño de **Modelo de Dominio Rico** (Rich Domain Model), donde las entidades encapsulan tanto el estado como el comportamiento y las reglas de validación:

- **`Persona` (Clase Abstracta)**: Factoriza los atributos y comportamiento común a individuos humanos (`nombre`, `apellido`, `dni`, `telefono`, `email`). Se implementó con herencia `@Inheritance(strategy = InheritanceType.JOINED)` para normalizar la base de datos relacional.
- **`Cliente`**: Especialización de `Persona`. Modela a los dueños de mascotas y gestiona su relación bidireccional mediante `agregarMascota(Mascota)` y el ciclo de vida de las mismas.
- **`Veterinario`**: Especialización de `Persona`. Añade su `matricula` y un conjunto de `especialidades` (`@ElementCollection` de tipo Enum `Especialidad`). Contiene la lógica de negocio para determinar si un nuevo turno se solapa con su agenda existente (`tieneTurnoSolapado`).
- **`Mascota`**: Representa a los pacientes de la clínica. Contiene fecha de nacimiento (`LocalDate`), especie (`EspecieAnimal`), raza y control de baja lógica (`activo`). Implementa métodos de dominio como `calcularEdad()` (empleando `java.time.Period`) y `getHistorial()`.
- **`Turno`**: Entidad medular del sistema. Vincula una mascota, un veterinario, un momento temporal (`LocalDateTime`) y una colección de servicios. Encapsula la **máquina de estados** (`PENDIENTE` -> `CONFIRMADO` -> `ATENDIDO` o `CANCELADO`), el cálculo de totales dinámicos e históricos (`getDuracionTotal()`, `getPrecioTotal()`) y la validación de anticipación de cancelación.
- **`DetalleServicio`**: Clase asociativa entre `Turno` y `Servicio`. Su propósito fundamental es congelar y resguardar el `precioAlMomento` y la `duracionAlMomento` para preservar la coherencia histórica contable.
- **Jerarquía de `Servicio`**: Clase abstracta base que unifica el comportamiento de todo servicio facturable con duración, especializándose en `Consulta`, `Vacunacion`, `Peluqueria` y `Guarderia`.
- **`TipoVacuna`**: Catálogo de vacunas con su enfermedad prevenida y periodicidad en meses. Calcula fechas de vencimiento y dictamina si una dosis continúa vigente.
- **`HistorialMedico`**: Registro clínico persistente asociado a la atención de un turno. Permite búsquedas y filtros por rango de fechas, profesional o servicios recibidos.

---

### 2. Respuestas a los Puntos Obligatorios de Justificación

#### A. Modelado de los Servicios: ¿Herencia o Enum?
Se optó firmemente por **Herencia (subclases por tipo de servicio)**:
- **Justificación**: Cada servicio del dominio exhibe atributos y comportamientos intrínsecamente divergentes que violarían el principio de responsabilidad única y cohesión si se forzaran en una sola clase con un enum:
  - `Consulta` necesita registrar y preservar `diagnostico` y `tratamiento`.
  - `Vacunacion` debe asociarse a un `TipoVacuna`, registrar dosis y verificar vigencia preventiva.
  - `Guarderia` maneja cupos diarios máximos y ocupados (`verificarCupo()`).
  - `Peluqueria` gestiona especificaciones cosméticas (`tipoCorte`).
- Gracias a la herencia polimórfica y al mapeo `@Inheritance(strategy = InheritanceType.JOINED)`, la base de datos mantiene integridad referencial limpia y el código Java aplica polimorfismo genuino (`generarHistorial()`, `esFacturable()`).

#### B. Precios Históricos
- **Mecanismo**: Se implementó el patrón de **Entidad Asociativa Snapshot** a través de `DetalleServicio`.
- Al agregar un servicio a un turno (`turno.agregarDetalle(servicio)`), `DetalleServicio` captura y almacena como atributos propios:
  ```java
  this.precioAlMomento = servicio.getPrecio();
  this.duracionAlMomento = servicio.getDuracion();
  ```
- De esta manera, si la clínica actualiza los aranceles de su catálogo el mes próximo, los turnos ya agendados o facturados en el pasado no sufren modificaciones en su `getPrecioTotal()`, garantizando la inmutabilidad de los reportes contables.

#### C. Cancelación de Turnos y Máquina de Estados
- **Borrado Lógico vs Físico**: Los turnos **no se borran físicamente** de la base de datos; su estado transiciona a `CANCELADO`.
- **Liberación de Agenda**: Al evaluar solapamientos de turnos futuros de veterinarios o mascotas, las consultas y los métodos de dominio ignoran explícitamente aquellos turnos con estado `CANCELADO`, liberando automáticamente el bloque horario.
- **Protección del Historial**: Un turno en estado `ATENDIDO` no puede cancelarse bajo ninguna circunstancia (`CancelacionInvalidaException`). Su registro en `HistorialMedico` permanece inalterable para garantizar el valor legal y clínico de la historia médica de la mascota.

#### D. Asociaciones Complejas y Multiplicidades
- `Cliente 1 ---> 1..* Mascota`: Mapeada como `@OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true)`. Una mascota no puede existir sin un cliente dueño.
- `Mascota 1 <--- 0..* Turno ---> 1 Veterinario`: Los turnos asocian obligatoriamente a una mascota y a un veterinario mediante claves foráneas `@ManyToOne(optional = false)`.
- `Turno 1 ---> 1..* DetalleServicio ---> 1 Servicio`: Permite que un turno combine múltiples servicios (ej. Consulta + Vacunación) preservando los precios históricos.

---

### 3. Ubicación de las Reglas de Negocio (Modelo de Dominio Rico)

Siguiendo la **"Regla de Oro"** de la consigna, la lógica de negocio se radicó en las entidades de dominio:
- **`Turno`**:
  - Máquina de estados: `confirmar()`, `atender()`, `cancelar(LocalDateTime momento)`.
  - Validación de 24 horas de antelación para cancelación: cálculo directo con `java.time.Duration`.
  - Cálculo de duración y costo total.
  - Detección de solapamiento temporal: `tieneSolapamientoCon(...)`.
- **`Veterinario`**:
  - Detección de solapamientos en su agenda: `tieneTurnoSolapado(...)`.
- **`TipoVacuna`**:
  - Determinación de vigencia temporal: `estaVigente(...)` y `getFechaVencimiento(...)`.
- **`Mascota`**:
  - Cálculo dinámico de edad cronológica: `calcularEdad()`.

La capa de **Servicios** (`TurnoService`, `ClienteService`, etc.) actúa como orquestadora de casos de uso y demarcación transaccional, sin secuestrar la lógica intrínseca que pertenece a las entidades.

---

### 4. Diagrama de Clases UML (Representación Textual Mermaid)

```mermaid
classDiagram
    class Persona {
        <<abstract>>
        -Long id
        -String nombre
        -String apellido
        -String dni
        -String telefono
        -String email
        +getNombreCompleto() String
    }

    class Cliente {
        +agregarMascota(Mascota m)
        +removerMascota(Mascota m)
        +getMascotasActivas() List~Mascota~
    }

    class Veterinario {
        -String matricula
        -Set~Especialidad~ especialidades
        +tieneTurnoSolapado(LocalDateTime inicio, int duracion) boolean
        +getTurnosPorFecha(LocalDate fecha) List~Turno~
    }

    class Mascota {
        -Long nroFicha
        -String nombre
        -String raza
        -LocalDate fechaNacimiento
        -EspecieAnimal especie
        -boolean activo
        +calcularEdad() int
        +getHistorial() List~Turno~
    }

    class Turno {
        -Long id
        -LocalDateTime fechaHora
        -TipoEstado estado
        +confirmar()
        +atender()
        +cancelar(LocalDateTime momento)
        +getDuracionTotal() int
        +getPrecioTotal() BigDecimal
        +agregarDetalle(Servicio s)
        +tieneSolapamientoCon(LocalDateTime inicio, int duracion) boolean
    }

    class DetalleServicio {
        -Long id
        -BigDecimal precioAlMomento
        -Integer duracionAlMomento
        +getPrecio() BigDecimal
        +getDuracion() int
    }

    class Servicio {
        <<abstract>>
        -Long id
        -String nombre
        -BigDecimal precio
        -Integer duracion
        +esFacturable() boolean
        +generarHistorial()* boolean
    }

    class Consulta {
        -String diagnostico
        -String tratamiento
        +registrarDiagnostico(String d, String t)
        +generarHistorial() boolean
    }

    class Vacunacion {
        -LocalDate fechaAplicacion
        -Integer dosis
        +verificarVigencia() boolean
        +generarHistorial() boolean
    }

    class Peluqueria {
        -String tipoCorte
        +generarHistorial() boolean
    }

    class Guarderia {
        -Integer cuposDiarios
        -Integer cuposOcupados
        +verificarCupo() boolean
        +ocuparCupo()
        +liberarCupo()
        +generarHistorial() boolean
    }

    class TipoVacuna {
        -Long id
        -String nombreComercial
        -String tipoEnfermedad
        -Integer periodicidadMeses
        +estaVigente(LocalDate fechaAplicacion) boolean
        +getFechaVencimiento(LocalDate fechaAplicacion) LocalDate
    }

    class HistorialMedico {
        -Long id
        -LocalDateTime fechaAtencion
        -String diagnostico
        -String tratamiento
        -String observaciones
        +archivarTurno(Turno t)
        +getRegistro() String
        +filtrarPorMascota(Mascota m) boolean
        +filtrarPorFecha(LocalDate f) boolean
        +filtrarPorTipoVacuna(TipoVacuna tv) boolean
        +filtrarPorServicio(Servicio s) boolean
    }

    Persona <|-- Cliente
    Persona <|-- Veterinario
    Cliente "1" *-- "1..*" Mascota : tiene
    Mascota "1" <-- "0..*" Turno : asignado_a
    Veterinario "1" <-- "0..*" Turno : atiende
    Turno "1" *-- "1..*" DetalleServicio : incluye
    DetalleServicio "0..*" --> "1" Servicio : referencia
    Servicio <|-- Consulta
    Servicio <|-- Vacunacion
    Servicio <|-- Peluqueria
    Servicio <|-- Guarderia
    Vacunacion "1..*" --> "1" TipoVacuna : tipo
    Turno "1" <--> "0..1" HistorialMedico : genera
```

---

### 5. Dificultades Encontradas y Soluciones Implementadas

1. **Gestión de Precios Dinámicos vs Consistencia Histórica**:
   - *Desafío*: Si el arancel de una consulta cambiaba en la tabla de servicios, los balances pasados se alteraban.
   - *Solución*: Implementación de `DetalleServicio` para almacenar una copia inmutable del precio y duración al momento del registro.
2. **Validación de Solapamiento Temporal con Duraciones Variables**:
   - *Desafío*: Los turnos no tienen una duración fija, sino que varían dinámicamente según la suma de los servicios seleccionados.
   - *Solución*: Comparación de intervalos abiertos `[inicioA, finA)` e `[inicioB, finB)` calculando `fin = inicio + getDuracionTotal()`. Se excluyen explícitamente los turnos en estado `CANCELADO`.
3. **Control Preventivo de Revacunación**:
   - *Desafío*: Evitar que se agende una vacunación a una mascota si aún cuenta con la dosis vigente.
   - *Solución*: Consulta a las atenciones previas en `HistorialMedico` y cálculo mediante `tipoVacuna.estaVigente(ultimaFecha, fechaTurnoPropuesta)`.

---

### 6. Funcionalidades Implementadas

- [x] **Gestión de Clientes y Mascotas**: Alta, edición, baja lógica, listado dinámico y búsqueda.
- [x] **Gestión de Turnos**: Calendario diario, validación de disponibilidad y solapamiento, programación múltiple de servicios, confirmación, atención médica con diagnóstico y cancelación sujeta a la regla de 24 horas.
- [x] **Historial Médico Clínico**: Búsqueda por mascota, orden cronológico de turnos atendidos, visualización de diagnósticos, tratamientos, vacunas y filtrado por fechas.
- [x] **Control de Vacunaciones**: Detección automática de dosis vencidas o próximas a vencer (30 días), alertas visuales y acción directa para agendar turno.
- [x] **Gestión de Veterinarios y Servicios**: Catálogo de servicios clínicos con duraciones y precios base, y registro de profesionales veterinarios con sus especialidades.
