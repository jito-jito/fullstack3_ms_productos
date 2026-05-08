package com.productos.productos.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Pruebas unitarias - ResourceNotFoundException")
class ResourceNotFoundExceptionTest {

    @Test
    @DisplayName("constructor con mensaje - almacena el mensaje correctamente")
    void constructorConMensaje_almacenaMensaje() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Recurso no encontrado");

        assertThat(ex.getMessage()).isEqualTo("Recurso no encontrado");
        assertThat(ex).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("constructor con mensaje y causa - almacena ambos valores")
    void constructorConMensajeYCausa_almacenaAmbos() {
        Throwable causa = new IllegalStateException("Causa original");
        ResourceNotFoundException ex = new ResourceNotFoundException("Recurso no encontrado", causa);

        assertThat(ex.getMessage()).isEqualTo("Recurso no encontrado");
        assertThat(ex.getCause()).isEqualTo(causa);
    }
}
