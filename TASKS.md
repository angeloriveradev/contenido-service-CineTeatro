# TASKS.md

## Objetivos
- [x] Todos los objetivos completados.

## Completadas
- [x] Agregar pruebas unitarias e integración para services y reglas de negocio.
- [x] Configurar el datasource de Supabase mediante variables de entorno y perfiles.
- [x] Implementar controladores REST con `@CrossOrigin` y `@Valid`.
- [x] Estructura de paquetes por capas.
- [x] Entidad `Contenido` y entidades restantes del modelo.
- [x] Relaciones N:M de `Contenido` con `Genero`, `Director`, `Formato` y `Reparto`.
- [x] Repositorios `JpaRepository` para todas las entidades.
- [x] DTOs de request y response para `Contenido` y catálogos.
- [x] `valoracion` como atributo de `Contenido` (puntaje editorial, decimal 0-5 con 1 decimal). Se elimina la entidad `Valoracion` y su capa completa (el frontend solo muestra el puntaje del contenido).
- [x] Reorganización de DTOs por entidad y mappers manuales.
- [x] CRUD básico de `Contenido` en la capa service.
- [x] `Contenido` sin borrado físico: activación/desactivación y creación visible (`activo = true`).
- [x] Relaciones N:M obligatorias en `ContenidoRequestDTO`.
- [x] CRUD básico de `Director` en la capa service.
- [x] CRUD básico de `Genero`, `Formato` y `Reparto` en la capa service.
- [x] Manejador global de excepciones con `ProblemDetail`.
- [x] Paquete Java renombrado a convención lowercase.
- [x] Optimización N+1: `EntityGraph` en `findById` y `@BatchSize` en las relaciones de `Contenido`.
- [x] Proyecto renombrado a `contenido-service` (carpeta, `artifactId`, `spring.application.name`, paquete `com.cine_teatro.contenidoservice`, clase principal y docs).
- [x] Los comentarios pasan a `comunidad-service` asociados a publicaciones.

## Opcionales (para completar)
- [ ] Reforzar en backend la validación de `clasificacionEdad` a los valores `0, 7, 14, 18`.
- [ ] Validar elementos no nulos y cantidad mínima en las colecciones de relaciones.
- [ ] Separar excepciones: `ResourceNotFoundException` (404) y `ConflictException` (409).
- [ ] Mejorar el mensaje al intentar eliminar un catálogo en uso.
- [ ] Agregar paginación y ordenamientos a los listados.
- [ ] Agregar métodos de búsqueda a los repositorios:
  - `ContenidoRepository`: `findByTituloContainingIgnoreCase`, `findByActivoTrue`, `findByTipoContenido`.
  - `GeneroRepository` / `DirectorRepository` / `FormatoRepository` / `RepartoRepository`: búsquedas por nombre.
