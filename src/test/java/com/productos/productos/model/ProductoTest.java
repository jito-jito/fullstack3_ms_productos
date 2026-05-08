package com.productos.productos.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Pruebas unitarias - Producto (modelo)")
class ProductoTest {

    @Test
    @DisplayName("constructor vacío - crea instancia con valores por defecto")
    void constructorVacio_creaInstancia() {
        Producto producto = new Producto();

        assertThat(producto).isNotNull();
        assertThat(producto.getId()).isNull();
        assertThat(producto.getNombre()).isNull();
    }

    @Test
    @DisplayName("constructor con parámetros - inicializa correctamente los campos")
    void constructorConParametros_inicializaCampos() {
        Producto producto = new Producto(
                "Laptop",
                "Laptop gamer",
                new BigDecimal("999.99"),
                "Electrónicos",
                10
        );

        assertThat(producto.getNombre()).isEqualTo("Laptop");
        assertThat(producto.getDescripcion()).isEqualTo("Laptop gamer");
        assertThat(producto.getPrecio()).isEqualByComparingTo("999.99");
        assertThat(producto.getCategoria()).isEqualTo("Electrónicos");
        assertThat(producto.getStock()).isEqualTo(10);
        assertThat(producto.getActivo()).isTrue();
        assertThat(producto.getFechaCreacion()).isNotNull();
        assertThat(producto.getFechaActualizacion()).isNotNull();
    }

    @Test
    @DisplayName("setters y getters - asignan y retornan valores correctamente")
    void settersGetters_funcionanCorrectamente() {
        Producto producto = new Producto();
        LocalDateTime ahora = LocalDateTime.now();

        producto.setId(5L);
        producto.setNombre("Mouse");
        producto.setDescripcion("Mouse inalámbrico");
        producto.setPrecio(new BigDecimal("29.99"));
        producto.setCategoria("Periféricos");
        producto.setStock(100);
        producto.setActivo(false);
        producto.setFechaCreacion(ahora);
        producto.setFechaActualizacion(ahora);

        assertThat(producto.getId()).isEqualTo(5L);
        assertThat(producto.getNombre()).isEqualTo("Mouse");
        assertThat(producto.getDescripcion()).isEqualTo("Mouse inalámbrico");
        assertThat(producto.getPrecio()).isEqualByComparingTo("29.99");
        assertThat(producto.getCategoria()).isEqualTo("Periféricos");
        assertThat(producto.getStock()).isEqualTo(100);
        assertThat(producto.getActivo()).isFalse();
        assertThat(producto.getFechaCreacion()).isEqualTo(ahora);
        assertThat(producto.getFechaActualizacion()).isEqualTo(ahora);
    }

    @Test
    @DisplayName("activo - valor por defecto es true en constructor con parámetros")
    void activo_valorPorDefectoEsTrue() {
        Producto producto = new Producto("Teclado", null, new BigDecimal("49.99"), "Periféricos", 5);

        assertThat(producto.getActivo()).isTrue();
    }

    @Test
    @DisplayName("descripcion - puede ser nula (campo opcional)")
    void descripcion_puedeSerNula() {
        Producto producto = new Producto("Teclado", null, new BigDecimal("49.99"), "Periféricos", 5);

        assertThat(producto.getDescripcion()).isNull();
    }
}
