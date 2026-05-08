package com.productos.productos.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.productos.productos.exception.GlobalExceptionHandler;
import com.productos.productos.exception.ResourceNotFoundException;
import com.productos.productos.model.Producto;
import com.productos.productos.service.ProductoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductoController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("Pruebas unitarias - ProductoController")
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductoService productoService;

    @Autowired
    private ObjectMapper objectMapper;

    private Producto productoBase;

    @BeforeEach
    void setUp() {
        productoBase = new Producto("Laptop", "Laptop gamer", new BigDecimal("999.99"), "Electrónicos", 10);
        productoBase.setId(1L);
        productoBase.setActivo(true);
    }

    // ============================================================
    // POST /api/productos
    // ============================================================

    @Test
    @DisplayName("POST /api/productos - crea producto y retorna 201")
    void crearProducto_retorna201() throws Exception {
        when(productoService.guardar(any(Producto.class))).thenReturn(productoBase);

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productoBase)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Laptop"))
                .andExpect(jsonPath("$.precio").value(999.99));

        verify(productoService, times(1)).guardar(any(Producto.class));
    }

    @Test
    @DisplayName("POST /api/productos - retorna 400 cuando nombre está vacío")
    void crearProducto_retorna400CuandoNombreVacio() throws Exception {
        Producto invalido = new Producto("", "desc", new BigDecimal("10.00"), "Cat", 1);

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest());

        verify(productoService, never()).guardar(any());
    }

    @Test
    @DisplayName("POST /api/productos - retorna 400 cuando precio es nulo")
    void crearProducto_retorna400CuandoPrecioNulo() throws Exception {
        Producto invalido = new Producto("Laptop", "desc", null, "Cat", 1);

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/productos - retorna 400 cuando nombre ya existe (IllegalArgumentException)")
    void crearProducto_retorna400CuandoNombreExiste() throws Exception {
        when(productoService.guardar(any(Producto.class)))
                .thenThrow(new IllegalArgumentException("El nombre ya está registrado: Laptop"));

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productoBase)))
                .andExpect(status().isBadRequest());
    }

    // ============================================================
    // GET /api/productos
    // ============================================================

    @Test
    @DisplayName("GET /api/productos - retorna 200 con lista de productos")
    void obtenerTodos_retorna200ConLista() throws Exception {
        Producto p2 = new Producto("Mouse", "Mouse USB", new BigDecimal("19.99"), "Periféricos", 30);
        p2.setId(2L);

        when(productoService.obtenerTodos()).thenReturn(Arrays.asList(productoBase, p2));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Laptop"))
                .andExpect(jsonPath("$[1].nombre").value("Mouse"));
    }

    @Test
    @DisplayName("GET /api/productos - retorna 200 con lista vacía")
    void obtenerTodos_retorna200ConListaVacia() throws Exception {
        when(productoService.obtenerTodos()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ============================================================
    // GET /api/productos/{id}
    // ============================================================

    @Test
    @DisplayName("GET /api/productos/{id} - retorna 200 con producto")
    void obtenerPorId_retorna200() throws Exception {
        when(productoService.obtenerPorId(1L)).thenReturn(productoBase);

        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Laptop"));
    }

    @Test
    @DisplayName("GET /api/productos/{id} - retorna 404 cuando no existe")
    void obtenerPorId_retorna404CuandoNoExiste() throws Exception {
        when(productoService.obtenerPorId(99L))
                .thenThrow(new ResourceNotFoundException("Producto no encontrado con ID: 99"));

        mockMvc.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound());
    }

    // ============================================================
    // PUT /api/productos/{id}
    // ============================================================

    @Test
    @DisplayName("PUT /api/productos/{id} - actualiza producto y retorna 200")
    void actualizarProducto_retorna200() throws Exception {
        Producto actualizado = new Producto("Laptop Pro", "Nueva desc", new BigDecimal("1299.99"), "Electrónicos", 5);
        actualizado.setId(1L);

        when(productoService.actualizar(eq(1L), any(Producto.class))).thenReturn(actualizado);

        mockMvc.perform(put("/api/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Laptop Pro"));
    }

    @Test
    @DisplayName("PUT /api/productos/{id} - retorna 404 cuando no existe")
    void actualizarProducto_retorna404CuandoNoExiste() throws Exception {
        when(productoService.actualizar(eq(99L), any(Producto.class)))
                .thenThrow(new ResourceNotFoundException("Producto no encontrado con ID: 99"));

        mockMvc.perform(put("/api/productos/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productoBase)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/productos/{id} - retorna 400 cuando datos son inválidos")
    void actualizarProducto_retorna400CuandoDatosInvalidos() throws Exception {
        Producto invalido = new Producto("A", "desc", new BigDecimal("10.00"), "Cat", 1);

        mockMvc.perform(put("/api/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest());
    }

    // ============================================================
    // DELETE /api/productos/{id}
    // ============================================================

    @Test
    @DisplayName("DELETE /api/productos/{id} - elimina producto y retorna 204")
    void eliminarProducto_retorna204() throws Exception {
        doNothing().when(productoService).eliminar(1L);

        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isNoContent());

        verify(productoService, times(1)).eliminar(1L);
    }

    @Test
    @DisplayName("DELETE /api/productos/{id} - retorna 404 cuando no existe")
    void eliminarProducto_retorna404CuandoNoExiste() throws Exception {
        doThrow(new ResourceNotFoundException("Producto no encontrado con ID: 99"))
                .when(productoService).eliminar(99L);

        mockMvc.perform(delete("/api/productos/99"))
                .andExpect(status().isNotFound());
    }
}
