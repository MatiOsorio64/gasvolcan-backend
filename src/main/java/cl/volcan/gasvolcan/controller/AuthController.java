package cl.volcan.gasvolcan.controller;

import cl.volcan.gasvolcan.dto.AuthResponse;
import cl.volcan.gasvolcan.dto.LoginRequest;
import cl.volcan.gasvolcan.dto.RegistroRequest;
import cl.volcan.gasvolcan.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Autenticación", description = "Login y registro. Devuelven un token JWT para usar en el resto de la API")
@SecurityRequirements // endpoints públicos: sin candado en Swagger
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Entrega un token JWT. Cópialo en el botón Authorize de Swagger.")
    @ApiResponse(responseCode = "200", description = "Credenciales correctas")
    @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos", content = @io.swagger.v3.oas.annotations.media.Content)
    public AuthResponse login(@Valid @RequestBody LoginRequest datos) {
        return service.login(datos);
    }

    @PostMapping("/registro")
    @Operation(summary = "Registrar un cliente", description = "Crea un usuario con rol CLIENTE y devuelve su token")
    @ApiResponse(responseCode = "201", description = "Usuario creado")
    @ApiResponse(responseCode = "409", description = "El correo ya existe", content = @io.swagger.v3.oas.annotations.media.Content)
    public ResponseEntity<AuthResponse> registro(@Valid @RequestBody RegistroRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrar(datos));
    }
}
