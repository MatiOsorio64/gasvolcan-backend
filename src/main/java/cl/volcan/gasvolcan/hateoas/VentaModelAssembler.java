package cl.volcan.gasvolcan.hateoas;

import cl.volcan.gasvolcan.controller.VentaController;
import cl.volcan.gasvolcan.controller.ClienteController;
import cl.volcan.gasvolcan.controller.ProductoController;
import cl.volcan.gasvolcan.model.Venta;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/** Agrega los enlaces HATEOAS (_links) a cada venta. */
@Component
public class VentaModelAssembler implements RepresentationModelAssembler<Venta, EntityModel<Venta>> {

    @Override
    public EntityModel<Venta> toModel(Venta entidad) {
        return EntityModel.of(entidad,
                linkTo(methodOn(ClienteController.class).buscarPorId(entidad.getClienteId())).withRel("cliente"),
                linkTo(methodOn(ProductoController.class).buscarPorId(entidad.getProductoId())).withRel("producto"),
                linkTo(methodOn(VentaController.class).buscarPorId(entidad.getId())).withSelfRel(),
                linkTo(methodOn(VentaController.class).obtenerTodos()).withRel("ventas"));
    }
}
