package cl.volcan.gasvolcan.util;

import cl.volcan.gasvolcan.model.Cliente;
import cl.volcan.gasvolcan.model.Producto;
import cl.volcan.gasvolcan.model.Usuario;
import cl.volcan.gasvolcan.model.Venta;
import net.datafaker.Faker;

import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

/** Genera datos de prueba aleatorios con DataFaker. */
public final class DatosPrueba {

    private static final Faker FAKER = new Faker(new Locale("es"));

    private DatosPrueba() {
    }

    public static Producto producto() {
        String categoria = FAKER.options().option("Cilindro", "Accesorio");
        Producto p = new Producto();
        p.setNombre(categoria + " " + FAKER.number().numberBetween(1, 99));
        p.setCategoria(categoria);
        p.setCapacidad(categoria.equals("Cilindro") ? FAKER.options().option("5 kg", "11 kg", "15 kg") : "No aplica");
        p.setPrecio(FAKER.number().numberBetween(1000, 30000));
        p.setStock(FAKER.number().numberBetween(0, 100));
        p.setDescripcion(FAKER.lorem().sentence(6));
        return p;
    }

    public static Cliente cliente() {
        Cliente c = new Cliente();
        c.setNombre(FAKER.name().firstName());
        c.setApellido(FAKER.name().lastName());
        c.setCorreo(FAKER.internet().emailAddress());
        c.setTelefono("+569" + FAKER.number().digits(8));
        c.setComuna(FAKER.options().option("Chillán", "San Carlos", "Bulnes", "Quillón"));
        c.setDireccion(FAKER.address().streetAddress());
        c.setTipoCliente(FAKER.options().option("Hogar", "Comercio"));
        return c;
    }

    public static Venta venta() {
        Venta v = new Venta();
        v.setClienteId((long) FAKER.number().numberBetween(1, 50));
        v.setProductoId((long) FAKER.number().numberBetween(1, 50));
        v.setCantidad(FAKER.number().numberBetween(1, 5));
        v.setTotal(FAKER.number().numberBetween(5000, 90000));
        v.setMetodoPago(FAKER.options().option("Efectivo", "Webpay", "Transferencia"));
        return v;
    }

    public static Usuario usuario(String rol, String contrasenaCifrada) {
        return new Usuario(null, FAKER.name().fullName(), FAKER.internet().emailAddress().toLowerCase(),
                contrasenaCifrada, rol);
    }

    public static List<Producto> productos(int cantidad) {
        return IntStream.range(0, cantidad).mapToObj(i -> producto()).toList();
    }
}
