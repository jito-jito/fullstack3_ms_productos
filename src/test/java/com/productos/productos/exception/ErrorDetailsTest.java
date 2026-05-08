package com.productos.productos.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Pruebas unitarias - ErrorDetails")
class ErrorDetailsTest {

    @Test
    @DisplayName("constructor con parámetros - inicializa todos los campos")
    void constructorConParametros_inicializaCampos() {
        LocalDateTime ahora = LocalDateTime.now();
        ErrorDetails error = new ErrorDetails(ahora, "Error de prueba", "uri=/api/test");

        assertThat(error.getTimestamp()).isEqualTo(ahora);
        assertThat(error.getMessage()).isEqualTo("Error de prueba");
        assertThat(error.getDetails()).isEqualTo("uri=/api/test");
    }

    @Test
    @DisplayName("constructor vacío - crea instancia sin valores")
    void constructorVacio_creaInstancia() {
        ErrorDetails error = new ErrorDetails();

        assertThat(error).isNotNull();
        assertThat(error.getTimestamp()).isNull();
        assertThat(error.getMessage()).isNull();
        assertThat(error.getDetails()).isNull();
    }

    @Test
    @DisplayName("setters - asignan valores correctamente")
    void setters_asignanValores() {
        ErrorDetails error = new ErrorDetails();
        LocalDateTime ahora = LocalDateTime.now();

        error.setTimestamp(ahora);
        error.setMessage("Mensaje de error");
        error.setDetails("uri=/api/productos/1");

        assertThat(error.getTimestamp()).isEqualTo(ahora);
        assertThat(error.getMessage()).isEqualTo("Mensaje de error");
        assertThat(error.getDetails()).isEqualTo("uri=/api/productos/1");
    }
}
