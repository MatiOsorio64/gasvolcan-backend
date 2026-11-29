package cl.volcan.gasvolcan.hateoas;

import cl.volcan.gasvolcan.model.Producto;
import cl.volcan.gasvolcan.model.Venta;
import cl.volcan.gasvolcan.util.DatosPrueba;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;

import static org.junit.jupiter.api.Assertions.*;

class ModelAssemblerTest {

    @Test
    void producto_incluyeEnlaceSelfYEnlaceALaColeccion() {
        Producto producto = DatosPrueba.producto();
        producto.setId(7L);

        EntityModel<Producto> modelo = new ProductoModelAssembler().toModel(producto);

        assertTrue(modelo.getRequiredLink(IanaLinkRelations.SELF).getHref().endsWith("/api/v1/productos/7"));
        assertTrue(modelo.getRequiredLink("productos").getHref().endsWith("/api/v1/productos"));
        assertEquals(producto, modelo.getContent());
    }

    @Test
    void venta_incluyeEnlacesAlClienteYAlProducto() {
        Venta venta = DatosPrueba.venta();
        venta.setId(3L);
        venta.setClienteId(11L);
        venta.setProductoId(22L);

        EntityModel<Venta> modelo = new VentaModelAssembler().toModel(venta);

        assertTrue(modelo.getRequiredLink("cliente").getHref().endsWith("/api/v1/clientes/11"));
        assertTrue(modelo.getRequiredLink("producto").getHref().endsWith("/api/v1/productos/22"));
        assertTrue(modelo.getRequiredLink(IanaLinkRelations.SELF).getHref().endsWith("/api/v1/ventas/3"));
    }
}
