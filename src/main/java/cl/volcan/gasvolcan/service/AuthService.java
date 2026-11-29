package cl.volcan.gasvolcan.service;

import cl.volcan.gasvolcan.dto.AuthResponse;
import cl.volcan.gasvolcan.dto.LoginRequest;
import cl.volcan.gasvolcan.dto.RegistroRequest;
import cl.volcan.gasvolcan.model.Usuario;
import cl.volcan.gasvolcan.repository.UsuarioRepository;
import cl.volcan.gasvolcan.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository repository, PasswordEncoder encoder, JwtService jwtService) {
        this.repository = repository;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest datos) {
        Usuario usuario = repository.findByCorreo(datos.correo().trim().toLowerCase())
                .filter(u -> encoder.matches(datos.contrasena(), u.getContrasena()))
                .orElseThrow(() -> new BadCredentialsException("Correo o contraseña incorrectos"));
        return respuesta(usuario);
    }

    public AuthResponse registrar(RegistroRequest datos) {
        String correo = datos.correo().trim().toLowerCase();
        if (repository.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese correo ya está registrado");
        }
        Usuario nuevo = new Usuario(null, datos.nombre().trim(), correo, encoder.encode(datos.contrasena()), "CLIENTE");
        return respuesta(repository.save(nuevo));
    }

    private AuthResponse respuesta(Usuario u) {
        return new AuthResponse(jwtService.generar(u), "Bearer", u.getCorreo(), u.getNombre(), u.getRol());
    }
}
