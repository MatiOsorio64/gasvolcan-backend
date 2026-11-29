package cl.volcan.gasvolcan.dto;

public record AuthResponse(String token, String tipo, String correo, String nombre, String rol) {
}
