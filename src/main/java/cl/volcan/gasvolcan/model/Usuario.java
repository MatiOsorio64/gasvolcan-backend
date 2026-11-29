package cl.volcan.gasvolcan.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(nullable = false, unique = true, length = 100)
    private String correo;

    // Hash BCrypt, nunca la contraseña en texto plano
    @Column(nullable = false, length = 100)
    private String contrasena;

    // ADMIN o CLIENTE
    @Column(nullable = false, length = 10)
    private String rol;
}
