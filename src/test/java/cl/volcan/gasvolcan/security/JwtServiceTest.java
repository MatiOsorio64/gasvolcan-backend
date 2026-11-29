package cl.volcan.gasvolcan.security;

import cl.volcan.gasvolcan.model.Usuario;
import cl.volcan.gasvolcan.util.DatosPrueba;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRETO = "clave-de-prueba-con-mas-de-32-caracteres-123456";

    private final JwtService jwt = new JwtService(SECRETO, 60);

    @Test
    void generar_crea_un_token_con_correo_y_rol() {
        Usuario usuario = DatosPrueba.usuario("ADMIN", "hash");

        String token = jwt.generar(usuario);
        Claims claims = jwt.leer(token);

        assertEquals(usuario.getCorreo(), claims.getSubject());
        assertEquals("ADMIN", claims.get("rol", String.class));
    }

    @Test
    void esValido_aceptaUnTokenRecienGenerado() {
        String token = jwt.generar(DatosPrueba.usuario("CLIENTE", "hash"));

        assertTrue(jwt.esValido(token));
    }

    @Test
    void esValido_rechazaUnTextoCualquiera() {
        assertFalse(jwt.esValido("esto-no-es-un-token"));
    }

    @Test
    void esValido_rechazaUnTokenFirmadoConOtraClave() {
        JwtService otro = new JwtService("otra-clave-distinta-con-mas-de-32-caracteres-999", 60);
        String token = otro.generar(DatosPrueba.usuario("ADMIN", "hash"));

        assertFalse(jwt.esValido(token));
    }

    @Test
    void esValido_rechazaUnTokenVencido() {
        JwtService vencido = new JwtService(SECRETO, -1);
        String token = vencido.generar(DatosPrueba.usuario("ADMIN", "hash"));

        assertFalse(jwt.esValido(token));
        assertThrows(JwtException.class, () -> jwt.leer(token));
    }
}
