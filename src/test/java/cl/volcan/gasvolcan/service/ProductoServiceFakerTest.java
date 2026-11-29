package cl.volcan.gasvolcan.service;

import cl.volcan.gasvolcan.model.Producto;
import cl.volcan.gasvolcan.repository.ProductoRepository;
import cl.volcan.gasvolcan.util.DatosPrueba;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas del servicio con datos aleatorios generados por DataFaker. */
@ExtendWith(MockitoExtension.class)
class ProductoServiceFakerTest {

    @Mock
    private ProductoRepository repository;

    @InjectMocks
    private ProductoService service;

    @Test
    void obtenerTodos_devuelveTodosLosProductosGenerados() {
        List<Producto> falsos = DatosPrueba.productos(15);
        when(repository.findAll()).thenReturn(falsos);

        List<Producto> resultado = service.obtenerTodos();

        assertEquals(15, resultado.size());
        resultado.forEach(p -> assertTrue(p.getPrecio() > 0));
    }

    @Test
    void guardar_ignoraElIdEnviadoYGuardaElProducto() {
        Producto falso = DatosPrueba.producto();
        falso.setId(999L);
        when(repository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto guardado = service.guardar(falso);

        assertNull(guardado.getId());
        assertEquals(falso.getNombre(), guardado.getNombre());
        verify(repository).save(falso);
    }

    @Test
    void buscarPorId_devuelveVacioSiNoExiste() {
        when(repository.findById(404L)).thenReturn(Optional.empty());

        assertTrue(service.buscarPorId(404L).isEmpty());
    }

    @Test
    void eliminar_devuelveFalseSiNoExiste() {
        when(repository.existsById(404L)).thenReturn(false);

        assertFalse(service.eliminar(404L));
    }
}
