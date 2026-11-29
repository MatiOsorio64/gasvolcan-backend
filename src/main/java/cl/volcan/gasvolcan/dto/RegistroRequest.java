package cl.volcan.gasvolcan.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroRequest(
        @Schema(example = "Ana Rojas")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre admite hasta 80 caracteres")
        String nombre,

        @Schema(example = "ana@gmail.com")
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        String correo,

        @Schema(example = "clave1234")
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 30, message = "La contraseña debe tener entre 6 y 30 caracteres")
        String contrasena) {
}
