package cl.volcan.gasvolcan.service;

import cl.volcan.gasvolcan.dto.AuthResponse;
import cl.volcan.gasvolcan.dto.LoginRequest;
import cl.volcan.gasvolcan.dto.RegistroRequest;
import cl.volcan.gasvolcan.model.Usuario;
import cl.volcan.gasvolcan.repository.UsuarioRepository;
import cl.volcan.gasvolcan.security.JwtService;
import cl.volcan.gasvolcan.util.DatosPrueba;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository repository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final JwtService jwt = new JwtService("clave-de-prueba-con-mas-de-32-caracteres-123456", 60);
    private AuthService service;

    @BeforeEach
    void preparar() {
        service = new AuthService(repository, encoder, jwt);
    }

    @Test
    void login_conCredencialesCorrectas_devuelveTokenValido() {
        Usuario usuario = DatosPrueba.usuario("CLIENTE", encoder.encode("clave1234"));
        when(repository.findByCorreo(usuario.getCorreo())).thenReturn(Optional.of(usuario));

        AuthResponse respuesta = service.login(new LoginRequest(usuario.getCorreo(), "clave1234"));

        assertEquals("Bearer", respuesta.tipo());
        assertEquals("CLIENTE", respuesta.rol());
        assertTrue(jwt.esValido(respuesta.token()));
    }

    @Test
    void login_conContrasenaIncorrecta_lanzaBadCredentials() {
        Usuario usuario = DatosPrueba.usuario("CLIENTE", encoder.encode("clave1234"));
        when(repository.findByCorreo(usuario.getCorreo())).thenReturn(Optional.of(usuario));

        assertThrows(BadCredentialsException.class,
                () -> service.login(new LoginRequest(usuario.getCorreo(), "otraClave")));
    }

    @Test
    void login_conCorreoInexistente_lanzaBadCredentials() {
        when(repository.findByCorreo("nadie@gmail.com")).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class,
                () -> service.login(new LoginRequest("nadie@gmail.com", "clave1234")));
    }

    @Test
    void registrar_guardaLaContrasenaCifradaYConRolCliente() {
        when(repository.existsByCorreo("ana@gmail.com")).thenReturn(false);
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        AuthResponse respuesta = service.registrar(new RegistroRequest("Ana", "Ana@Gmail.com", "clave1234"));

        assertEquals("CLIENTE", respuesta.rol());
        assertEquals("ana@gmail.com", respuesta.correo());
        verify(repository).save(org.mockito.ArgumentMatchers.argThat(u ->
                !u.getContrasena().equals("clave1234") && encoder.matches("clave1234", u.getContrasena())));
    }

    @Test
    void registrar_conCorreoRepetido_lanzaConflicto() {
        when(repository.existsByCorreo("ana@gmail.com")).thenReturn(true);

        assertThrows(ResponseStatusException.class,
                () -> service.registrar(new RegistroRequest("Ana", "ana@gmail.com", "clave1234")));
        verify(repository, never()).save(any());
    }
}
