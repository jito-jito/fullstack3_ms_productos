# Reporte de Pruebas Unitarias — ms-productos

**Fecha:** 07 de mayo de 2026  
**Herramientas:** JUnit 5 · Mockito · MockMvc · JaCoCo 0.8.11

---

## Resumen de cobertura

| Métrica | Resultado |
|---|---|
| Total de tests | **45** |
| Fallos | **0** |
| Cobertura de instrucciones | **90%** |
| Cobertura de ramas | **100%** |

### Cobertura por paquete

| Paquete | Cobertura |
|---|---|
| `service` | 100% |
| `controller` | 100% |
| `config` | 100% |
| `exception` | 86% |
| `model` | 75% |

> El reporte completo de JaCoCo se genera en `target/site/jacoco/index.html` al ejecutar `./mvnw verify`.

---

## Archivos de test

### `ProductoServiceTest` — 18 tests
Pruebas unitarias de la capa de servicio usando Mockito para aislar el repositorio.

| Test | Escenario |
|---|---|
| `obtenerTodos_retornaListaConProductos` | Lista con productos existentes |
| `obtenerTodos_retornaListaVacia` | Lista vacía cuando no hay productos |
| `obtenerPorId_retornaProductoCuandoExiste` | Producto encontrado por ID |
| `obtenerPorId_lanzaExcepcionCuandoNoExiste` | `ResourceNotFoundException` con ID inexistente |
| `guardar_guardaProductoExitosamente` | Guardado exitoso |
| `guardar_lanzaExcepcionCuandoNombreExiste` | `IllegalArgumentException` por nombre duplicado |
| `guardar_lanzaExcepcionCuandoPrecioEsCero` | `IllegalArgumentException` por precio = 0 |
| `guardar_lanzaExcepcionCuandoPrecioNegativo` | `IllegalArgumentException` por precio negativo |
| `guardar_lanzaExcepcionCuandoStockNegativo` | `IllegalArgumentException` por stock < 0 |
| `actualizar_actualizaProductoExitosamenteMismoNombre` | Actualización con mismo nombre |
| `actualizar_actualizaProductoExitosamenteNombreDistinto` | Actualización con nombre nuevo disponible |
| `actualizar_lanzaExcepcionCuandoNoExiste` | `ResourceNotFoundException` al actualizar ID inexistente |
| `actualizar_lanzaExcepcionCuandoNombreDuplicado` | `IllegalArgumentException` por nombre ya en uso |
| `actualizar_lanzaExcepcionCuandoPrecioInvalido` | `IllegalArgumentException` por precio inválido |
| `actualizar_lanzaExcepcionCuandoStockNegativo` | `IllegalArgumentException` por stock negativo |
| `actualizar_actualizaTodosLosCampos` | Verificación de actualización de todos los campos |
| `eliminar_desactivaProducto` | Soft delete: `activo = false` |
| `eliminar_lanzaExcepcionCuandoNoExiste` | `ResourceNotFoundException` al eliminar ID inexistente |

---

### `ProductoControllerTest` — 13 tests
Pruebas de la capa HTTP usando `MockMvc` con el servicio mockeado.

| Test | Método / Ruta | Código esperado |
|---|---|---|
| `crearProducto_retorna201` | `POST /api/productos` | 201 Created |
| `crearProducto_retorna400CuandoNombreVacio` | `POST /api/productos` | 400 Bad Request |
| `crearProducto_retorna400CuandoPrecioNulo` | `POST /api/productos` | 400 Bad Request |
| `crearProducto_retorna400CuandoNombreExiste` | `POST /api/productos` | 400 Bad Request |
| `obtenerTodos_retorna200ConLista` | `GET /api/productos` | 200 OK (lista con 2 items) |
| `obtenerTodos_retorna200ConListaVacia` | `GET /api/productos` | 200 OK (lista vacía) |
| `obtenerPorId_retorna200` | `GET /api/productos/1` | 200 OK |
| `obtenerPorId_retorna404CuandoNoExiste` | `GET /api/productos/99` | 404 Not Found |
| `actualizarProducto_retorna200` | `PUT /api/productos/1` | 200 OK |
| `actualizarProducto_retorna404CuandoNoExiste` | `PUT /api/productos/99` | 404 Not Found |
| `actualizarProducto_retorna400CuandoDatosInvalidos` | `PUT /api/productos/1` | 400 Bad Request |
| `eliminarProducto_retorna204` | `DELETE /api/productos/1` | 204 No Content |
| `eliminarProducto_retorna404CuandoNoExiste` | `DELETE /api/productos/99` | 404 Not Found |

---

### `GlobalExceptionHandlerTest` — 3 tests
Pruebas del manejador global de excepciones verificando estructura y código HTTP de la respuesta.

| Test | Excepción manejada | Código esperado |
|---|---|---|
| `handleResourceNotFoundException_retorna404` | `ResourceNotFoundException` | 404 Not Found |
| `handleMethodArgumentNotValid_retorna400` | `MethodArgumentNotValidException` | 400 Bad Request |
| `handleIllegalArgumentException_retorna400` | `IllegalArgumentException` | 400 Bad Request |

---

### `ProductoTest` — 5 tests
Pruebas del modelo de entidad `Producto`.

| Test | Escenario |
|---|---|
| `constructorVacio_creaInstancia` | Constructor vacío no lanza excepción |
| `constructorConParametros_inicializaCampos` | Todos los campos se asignan correctamente |
| `settersGetters_funcionanCorrectamente` | Getters y setters operan sin errores |
| `activo_valorPorDefectoEsTrue` | `activo` se inicializa en `true` |
| `descripcion_puedeSerNula` | Campo `descripcion` es opcional |

---

### `ErrorDetailsTest` — 3 tests

| Test | Escenario |
|---|---|
| `constructorConParametros_inicializaCampos` | Constructor con parámetros inicializa los 3 campos |
| `constructorVacio_creaInstancia` | Constructor vacío genera instancia sin valores |
| `setters_asignanValores` | Setters asignan correctamente los valores |

---

### `ResourceNotFoundExceptionTest` — 2 tests

| Test | Escenario |
|---|---|
| `constructorConMensaje_almacenaMensaje` | Mensaje se propaga correctamente |
| `constructorConMensajeYCausa_almacenaAmbos` | Mensaje y causa se almacenan correctamente |

---

## Cómo ejecutar los tests

```bash
# Ejecutar tests y generar reporte de cobertura
./mvnw verify

# Solo tests (sin verificar umbral de cobertura)
./mvnw test

# Reporte JaCoCo
open target/site/jacoco/index.html
```
