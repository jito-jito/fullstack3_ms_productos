package com.productos.productos.service;

import com.productos.productos.exception.ResourceNotFoundException;
import com.productos.productos.model.Producto;
import com.productos.productos.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias - ProductoService")
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    private Producto productoBase;

    @BeforeEach
    void setUp() {
        productoBase = new Producto("Laptop", "Laptop gamer", new BigDecimal("999.99"), "Electrónicos", 10);
        productoBase.setId(1L);
        productoBase.setActivo(true);
    }

    // ============================================================
    // obtenerTodos
    // ============================================================

    @Test
    @DisplayName("obtenerTodos - retorna lista con productos")
    void obtenerTodos_retornaListaConProductos() {
        Producto p2 = new Producto("Mouse", "Mouse inalámbrico", new BigDecimal("29.99"), "Periféricos", 50);
        p2.setId(2L);
        when(productoRepository.findAll()).thenReturn(Arrays.asList(productoBase, p2));

        List<Producto> resultado = productoService.obtenerTodos();

        assertThat(resultado).hasSize(2);
        assertThat(resultado.get(0).getNombre()).isEqualTo("Laptop");
        verify(productoRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("obtenerTodos - retorna lista vacía cuando no hay productos")
    void obtenerTodos_retornaListaVacia() {
        when(productoRepository.findAll()).thenReturn(Collections.emptyList());

        List<Producto> resultado = productoService.obtenerTodos();

        assertThat(resultado).isEmpty();
        verify(productoRepository, times(1)).findAll();
    }

    // ============================================================
    // obtenerPorId
    // ============================================================

    @Test
    @DisplayName("obtenerPorId - retorna producto cuando existe")
    void obtenerPorId_retornaProductoCuandoExiste() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoBase));

        Producto resultado = productoService.obtenerPorId(1L);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getNombre()).isEqualTo("Laptop");
    }

    @Test
    @DisplayName("obtenerPorId - lanza ResourceNotFoundException cuando no existe")
    void obtenerPorId_lanzaExcepcionCuandoNoExiste() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.obtenerPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ============================================================
    // guardar
    // ============================================================

    @Test
    @DisplayName("guardar - guarda producto exitosamente")
    void guardar_guardaProductoExitosamente() {
        when(productoRepository.existsByNombre("Laptop")).thenReturn(false);
        when(productoRepository.save(any(Producto.class))).thenReturn(productoBase);

        Producto resultado = productoService.guardar(productoBase);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getNombre()).isEqualTo("Laptop");
        verify(productoRepository, times(1)).save(productoBase);
    }

    @Test
    @DisplayName("guardar - lanza IllegalArgumentException cuando el nombre ya existe")
    void guardar_lanzaExcepcionCuandoNombreExiste() {
        when(productoRepository.existsByNombre("Laptop")).thenReturn(true);

        assertThatThrownBy(() -> productoService.guardar(productoBase))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Laptop");

        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("guardar - lanza IllegalArgumentException cuando precio es cero")
    void guardar_lanzaExcepcionCuandoPrecioEsCero() {
        productoBase.setPrecio(BigDecimal.ZERO);
        when(productoRepository.existsByNombre("Laptop")).thenReturn(false);

        assertThatThrownBy(() -> productoService.guardar(productoBase))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("precio");

        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("guardar - lanza IllegalArgumentException cuando precio es negativo")
    void guardar_lanzaExcepcionCuandoPrecioNegativo() {
        productoBase.setPrecio(new BigDecimal("-1.00"));
        when(productoRepository.existsByNombre("Laptop")).thenReturn(false);

        assertThatThrownBy(() -> productoService.guardar(productoBase))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("precio");
    }

    @Test
    @DisplayName("guardar - lanza IllegalArgumentException cuando stock es negativo")
    void guardar_lanzaExcepcionCuandoStockNegativo() {
        productoBase.setStock(-1);
        when(productoRepository.existsByNombre("Laptop")).thenReturn(false);

        assertThatThrownBy(() -> productoService.guardar(productoBase))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("stock");
    }

    // ============================================================
    // actualizar
    // ============================================================

    @Test
    @DisplayName("actualizar - actualiza producto exitosamente con mismo nombre")
    void actualizar_actualizaProductoExitosamenteMismoNombre() {
        Producto actualizado = new Producto("Laptop", "Descripción nueva", new BigDecimal("1099.99"), "Electrónicos", 5);

        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoBase));
        when(productoRepository.save(any(Producto.class))).thenReturn(productoBase);

        Producto resultado = productoService.actualizar(1L, actualizado);

        assertThat(resultado).isNotNull();
        verify(productoRepository, times(1)).save(any(Producto.class));
    }

    @Test
    @DisplayName("actualizar - actualiza producto exitosamente con nombre distinto")
    void actualizar_actualizaProductoExitosamenteNombreDistinto() {
        Producto actualizado = new Producto("Laptop Pro", "Descripción nueva", new BigDecimal("1099.99"), "Electrónicos", 5);

        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoBase));
        when(productoRepository.existsByNombre("Laptop Pro")).thenReturn(false);
        when(productoRepository.save(any(Producto.class))).thenReturn(productoBase);

        Producto resultado = productoService.actualizar(1L, actualizado);

        assertThat(resultado).isNotNull();
        verify(productoRepository, times(1)).save(any(Producto.class));
    }

    @Test
    @DisplayName("actualizar - lanza ResourceNotFoundException cuando no existe el producto")
    void actualizar_lanzaExcepcionCuandoNoExiste() {
        Producto actualizado = new Producto("Laptop", "desc", new BigDecimal("999.99"), "Electrónicos", 5);
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.actualizar(99L, actualizado))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("actualizar - lanza IllegalArgumentException cuando nuevo nombre ya está en uso")
    void actualizar_lanzaExcepcionCuandoNombreDuplicado() {
        Producto actualizado = new Producto("Mouse", "desc", new BigDecimal("999.99"), "Electrónicos", 5);

        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoBase));
        when(productoRepository.existsByNombre("Mouse")).thenReturn(true);

        assertThatThrownBy(() -> productoService.actualizar(1L, actualizado))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Mouse");
    }

    @Test
    @DisplayName("actualizar - lanza IllegalArgumentException cuando precio es inválido")
    void actualizar_lanzaExcepcionCuandoPrecioInvalido() {
        Producto actualizado = new Producto("Laptop", "desc", BigDecimal.ZERO, "Electrónicos", 5);

        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoBase));

        assertThatThrownBy(() -> productoService.actualizar(1L, actualizado))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("precio");
    }

    @Test
    @DisplayName("actualizar - lanza IllegalArgumentException cuando stock es negativo")
    void actualizar_lanzaExcepcionCuandoStockNegativo() {
        Producto actualizado = new Producto("Laptop", "desc", new BigDecimal("999.99"), "Electrónicos", -1);

        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoBase));

        assertThatThrownBy(() -> productoService.actualizar(1L, actualizado))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("stock");
    }

    @Test
    @DisplayName("actualizar - actualiza todos los campos correctamente")
    void actualizar_actualizaTodosLosCampos() {
        Producto actualizado = new Producto("Laptop Pro", "Nueva desc", new BigDecimal("1299.99"), "Gaming", 20);

        Producto existente = new Producto("Laptop", "Desc vieja", new BigDecimal("999.99"), "Electrónicos", 10);
        existente.setId(1L);

        when(productoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(productoRepository.existsByNombre("Laptop Pro")).thenReturn(false);
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto resultado = productoService.actualizar(1L, actualizado);

        assertThat(resultado.getNombre()).isEqualTo("Laptop Pro");
        assertThat(resultado.getDescripcion()).isEqualTo("Nueva desc");
        assertThat(resultado.getPrecio()).isEqualByComparingTo("1299.99");
        assertThat(resultado.getCategoria()).isEqualTo("Gaming");
        assertThat(resultado.getStock()).isEqualTo(20);
    }

    // ============================================================
    // eliminar
    // ============================================================

    @Test
    @DisplayName("eliminar - desactiva producto (soft delete)")
    void eliminar_desactivaProducto() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoBase));
        when(productoRepository.save(any(Producto.class))).thenReturn(productoBase);

        productoService.eliminar(1L);

        assertThat(productoBase.getActivo()).isFalse();
        verify(productoRepository, times(1)).save(productoBase);
    }

    @Test
    @DisplayName("eliminar - lanza ResourceNotFoundException cuando no existe")
    void eliminar_lanzaExcepcionCuandoNoExiste() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.eliminar(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(productoRepository, never()).save(any());
    }
}
