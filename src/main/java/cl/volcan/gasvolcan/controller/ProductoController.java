package cl.volcan.gasvolcan.controller;

import cl.volcan.gasvolcan.hateoas.ProductoModelAssembler;
import cl.volcan.gasvolcan.model.Producto;
import cl.volcan.gasvolcan.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v1/productos")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Productos", description = "Cilindros y accesorios de gas")
public class ProductoController {

    private final ProductoService service;
    private final ProductoModelAssembler assembler;

    public ProductoController(ProductoService service, ProductoModelAssembler assembler) {
        this.service = service;
        this.assembler = assembler;
    }

    @GetMapping
    @Operation(summary = "Obtener todos", description = "Lista con enlaces HATEOAS. Requiere token JWT.")
    @ApiResponse(responseCode = "200", description = "Lista obtenida")
    public CollectionModel<EntityModel<Producto>> obtenerTodos() {
        return assembler.toCollectionModel(service.obtenerTodos())
                .add(linkTo(methodOn(ProductoController.class).obtenerTodos()).withSelfRel());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar por ID", description = "Devuelve el registro con sus enlaces HATEOAS")
    @ApiResponse(responseCode = "200", description = "Encontrado")
    @ApiResponse(responseCode = "404", description = "No existe", content = @Content)
    public ResponseEntity<EntityModel<Producto>> buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear")
    @ApiResponse(responseCode = "201", description = "Creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content)
    @ApiResponse(responseCode = "403", description = "Rol sin permiso", content = @Content)
    public ResponseEntity<EntityModel<Producto>> crear(@Valid @RequestBody Producto producto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(service.guardar(producto)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar", description = "Solo ADMIN")
    @ApiResponse(responseCode = "200", description = "Actualizado")
    @ApiResponse(responseCode = "404", description = "No existe", content = @Content)
    public ResponseEntity<EntityModel<Producto>> actualizar(@PathVariable Long id, @Valid @RequestBody Producto producto) {
        return service.actualizar(id, producto)
                .map(assembler::toModel)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar", description = "Solo ADMIN")
    @ApiResponse(responseCode = "204", description = "Eliminado")
    @ApiResponse(responseCode = "404", description = "No existe", content = @Content)
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        return service.eliminar(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
