package cl.volcan.gasvolcan.integracion;

import cl.volcan.gasvolcan.model.Producto;
import cl.volcan.gasvolcan.model.Usuario;
import cl.volcan.gasvolcan.repository.ProductoRepository;
import cl.volcan.gasvolcan.repository.UsuarioRepository;
import cl.volcan.gasvolcan.util.DatosPrueba;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba la API completa (seguridad JWT + HATEOAS) con una base H2 en memoria.
 * En esta prueba Flyway se desactiva: H2 crea las tablas a partir de las entidades.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:gastest;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class SeguridadIntegracionTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UsuarioRepository usuarios;
    @Autowired
    private ProductoRepository productos;
    @Autowired
    private PasswordEncoder encoder;
    @Autowired
    private ObjectMapper json;

    private Usuario admin;
    private Usuario cliente;

    @BeforeEach
    void preparar() {
        usuarios.deleteAll();
        productos.deleteAll();
        admin = usuarios.save(DatosPrueba.usuario("ADMIN", encoder.encode("admin1234")));
        cliente = usuarios.save(DatosPrueba.usuario("CLIENTE", encoder.encode("cliente123")));
        productos.save(DatosPrueba.producto());
    }

    private String tokenDe(Usuario u, String contrasena) throws Exception {
        String cuerpo = json.writeValueAsString(java.util.Map.of("correo", u.getCorreo(), "contrasena", contrasena));
        String respuesta = mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(respuesta).get("token").asText();
    }

    @Test
    void sinToken_losEndpointsProtegidosRespondenNoAutenticado() throws Exception {
        mvc.perform(get("/api/v1/productos")).andExpect(status().isUnauthorized());
    }

    @Test
    void loginConClaveIncorrecta_responde401() throws Exception {
        String cuerpo = json.writeValueAsString(java.util.Map.of("correo", admin.getCorreo(), "contrasena", "mala"));

        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void conToken_elGetDevuelveLaListaConEnlacesHateoas() throws Exception {
        String token = tokenDe(cliente, "cliente123");

        mvc.perform(get("/api/v1/productos").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    void conToken_elGetPorIdIncluyeLinkSelf() throws Exception {
        String token = tokenDe(admin, "admin1234");
        Long id = productos.findAll().get(0).getId();

        mvc.perform(get("/api/v1/productos/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.productos.href").exists());
    }

    @Test
    void cliente_noPuedeCrearProductos_responde403() throws Exception {
        String token = tokenDe(cliente, "cliente123");
        Producto nuevo = DatosPrueba.producto();

        mvc.perform(post("/api/v1/productos").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(nuevo)))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_puedeCrearProductos_responde201() throws Exception {
        String token = tokenDe(admin, "admin1234");
        Producto nuevo = DatosPrueba.producto();

        mvc.perform(post("/api/v1/productos").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(nuevo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    void cliente_noPuedeListarClientes_responde403() throws Exception {
        String token = tokenDe(cliente, "cliente123");

        mvc.perform(get("/api/v1/clientes").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void cliente_noPuedeListarVentas_responde403() throws Exception {
        String token = tokenDe(cliente, "cliente123");

        mvc.perform(get("/api/v1/ventas").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_puedeListarClientes_responde200() throws Exception {
        String token = tokenDe(admin, "admin1234");

        mvc.perform(get("/api/v1/clientes").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
}
