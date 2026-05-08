package com.productos.productos.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.productos.productos.controller.ProductoController;
import com.productos.productos.model.Producto;
import com.productos.productos.service.ProductoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductoController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("Pruebas unitarias - GlobalExceptionHandler")
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductoService productoService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("handleResourceNotFoundException - retorna 404 con detalles del error")
    void handleResourceNotFoundException_retorna404() throws Exception {
        when(productoService.obtenerPorId(99L))
                .thenThrow(new ResourceNotFoundException("Producto no encontrado con ID: 99"));

        mockMvc.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Producto no encontrado con ID: 99"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.details").exists());
    }

    @Test
    @DisplayName("handleMethodArgumentNotValid - retorna 400 con mensajes de validación")
    void handleMethodArgumentNotValid_retorna400() throws Exception {
        // Nombre con 1 char viola @Size(min=2)
        Producto invalido = new Producto("A", "desc", new BigDecimal("10.00"), "Cat", 1);

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("handleIllegalArgumentException - retorna 400 con mensaje de error")
    void handleIllegalArgumentException_retorna400() throws Exception {
        Producto producto = new Producto("Laptop", "desc", new BigDecimal("999.99"), "Electrónicos", 10);

        when(productoService.guardar(any(Producto.class)))
                .thenThrow(new IllegalArgumentException("El nombre ya está registrado: Laptop"));

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(producto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El nombre ya está registrado: Laptop"));
    }
}
