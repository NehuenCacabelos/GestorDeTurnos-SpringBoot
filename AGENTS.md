# AGENTS.md — Contexto y Reglas de Desarrollo

## 1. Contexto Académico y Propósito del Proyecto
Este repositorio corresponde al **Trabajo Final de Ingeniería de Software II** (Analista de Sistemas, 3° año - HILET), bajo la **Opción 2 – Spring**.
El sistema a desarrollar es una aplicación web de **Gestión de Turnos** que debe cumplir con los criterios de evaluación de la cátedra:
- Aplicación del patrón arquitectónico **MVC** y separación estricta de capas.
- Persistencia relacional con **Spring Data JPA** sobre MySQL.
- Generalización y escalabilidad mediante **interfaces genéricas e inyección de dependencias por interfaz**.
- Validación de datos y manejo controlado de errores.
- Paginación de listados y almacenamiento físico de imágenes en el servidor.
- **Módulo de Investigación Extra (25% de la calificación):** Incorporación de un módulo avanzado no visto en clase (ej. **Spring Security** o **Spring Cloud / microservicios**), sobre el cual el estudiante deberá defender qué dificultades y facilidades encontró al integrarlo.

---

## 2. Stack Tecnológico y Configuración Base
- **Lenguaje:** Java 21
- **Framework:** Spring Boot 3.5.x
- **Gestor de dependencias:** Maven
- **Motor de plantillas (Vista):** Thymeleaf (Server-Side Rendering)
- **Persistencia:** Spring Data JPA / Hibernate
- **Base de datos:** MySQL (`com.mysql.cj.jdbc.Driver` / `MySQLDialect`)
- **Validaciones:** Jakarta Bean Validation (`spring-boot-starter-validation`)
- **Utilidades de desarrollo:** Spring Boot DevTools, Lombok

---

## 3. Arquitectura y Reglas de Codificación (Estándar de Cátedra)

### A. Estructura de Paquetes
Todas las clases y subpaquetes **deben** crearse dentro del paquete base donde reside la clase principal anotada con `@SpringBootApplication` (para garantizar el escaneo automático de componentes de Spring):
```text
<package-base>/
├── config/          # Configuraciones (ej. WebMvcConfigurer para recursos/imágenes, seguridad)
├── controllers/     # Controladores MVC (@Controller) que atienden peticiones HTTP y retornan vistas
├── entities/        # Entidades del modelo de dominio (@Entity)
├── repositories/    # Interfaces de acceso a datos (@Repository)
└── services/        # Interfaces genéricas, interfaces específicas e implementaciones (@Service)
```

### B. Capa de Modelo / Entidades (`entities/`)
- Anotar las clases con `@Entity` y `@Table(name = "nombre_tabla")`.
- Definir claves primarias con `@Id` y `@GeneratedValue(strategy = GenerationType.IDENTITY)` de tipo `Long`.
- Implementar `Serializable` cuando corresponda.
- Incluir constructores con y sin argumentos, getters y setters.
- Aplicar anotaciones de validación (`@NotEmpty`, `@NotNull`, `@Email`, `@Size`, etc.) directamente sobre los atributos de las entidades.

### C. Capa de Acceso a Datos (`repositories/`)
- Nombrar las interfaces con prefijo `I` (ej. `IClienteRepository`, `ITurnoRepository`).
- Extender `JpaRepository<Entidad, Long>` (o `CrudRepository`) para automatizar consultas y soportar paginación (`Pageable`).
- Anotar con `@Repository`.

### D. Capa de Servicios (`services/`) — Regla de Generalización
La cátedra evalúa explícitamente la desvinculación mediante interfaces y genéricos:
- **Interfaz Genérica Base:** Debe existir `IService<T>` definiendo operaciones comunes (`save(T t)`, `findAll()`, `findById(Long id)`, `deleteById(Long id)`).
- **Interfaces Específicas por Entidad:** Deben extender la interfaz genérica (ej. `IClienteService extends IService<Cliente>`) y declarar métodos particulares de negocio o paginación (`Page<T> findAll(Pageable page)`).
- **Implementaciones Concretas:** Clases anotadas con `@Service` (ej. `ClienteService implements IClienteService`).
  - Deben anotar sus métodos con `@Transactional` (y `@Transactional(readOnly = true)` en consultas de lectura) para garantizar atomicidad y rollback ante fallos.
  - Deben inyectar las interfaces de repositorio (`@Autowired` o por constructor), nunca clases concretas.

### E. Capa de Controladores (`controllers/`) y Vistas (`templates/`)
- Utilizar `@Controller` para el flujo web MVC (retornando nombres de plantillas Thymeleaf) y `@RequestMapping` para organizar las rutas base de cada entidad.
- **Inyección de Dependencias:** Los controladores deben inyectar siempre la interfaz del servicio (`I...Service`), nunca la clase de implementación concreta.
- **Validaciones en Endpoints:** En métodos `POST` de guardado/edición, utilizar `@Valid` junto con `BindingResult` para capturar errores de validación y devolver al usuario a la vista del formulario mostrando los mensajes de error sin perder los datos ingresados.
- **Archivos en Servidor:** El guardado de imágenes se realiza en directorio físico del servidor mediante `MultipartFile`, almacenando la ruta o nombre del archivo en la entidad y exponiendo el directorio como recurso estático.

---

## 4. Reglas de Colaboración, Git y Modo de Trabajo con el Usuario
- **Idioma de los commits:** Todos los mensajes de commit en Git deben redactarse en **español**.
- **Sin iniciativa propia de tareas:** No generes ni modifiques archivos por adelantado ni asumas el siguiente paso del proyecto. Esperá siempre la instrucción concreta del usuario en el chat sobre qué componente o funcionalidad trabajar.
- **Protocolo Estricto para el Módulo de Investigación Extra:**
  - El trabajo de investigación (como Spring Security, Spring Cloud, o cualquier tecnología no cubierta en los apuntes base de la cátedra) debe construirse en conjunto con el usuario.
  - **PROHIBIDO** escribir o generar código de este módulo de forma directa sin antes haberlo explicado.
  - Cuando el usuario pida abordar el tema de investigación, primero debés enseñarle cómo funciona, explicar su arquitectura, qué dependencias requiere, cómo se integra con el resto del proyecto y qué dificultades/ventajas presenta (ya que el usuario debe defenderlo oralmente). Recién cuando el usuario confirme que lo entendió y pida implementarlo, se procede a escribir el código paso a paso.
- **Claridad Pedagógica:** Al implementar patrones clave de la cátedra (inyección por interfaz, `@Transactional`, `Pageable`, `BindingResult`), explicá brevemente el porqué técnico de cada decisión para reforzar la preparación del examen oral.
