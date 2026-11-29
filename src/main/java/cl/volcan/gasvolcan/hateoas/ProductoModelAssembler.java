package cl.volcan.gasvolcan.hateoas;

import cl.volcan.gasvolcan.controller.ProductoController;
import cl.volcan.gasvolcan.model.Producto;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/** Agrega los enlaces HATEOAS (_links) a cada producto. */
@Component
public class ProductoModelAssembler implements RepresentationModelAssembler<Producto, EntityModel<Producto>> {

    @Override
    public EntityModel<Producto> toModel(Producto entidad) {
        return EntityModel.of(entidad,
                linkTo(methodOn(ProductoController.class).buscarPorId(entidad.getId())).withSelfRel(),
                linkTo(methodOn(ProductoController.class).obtenerTodos()).withRel("productos"));
    }
}
