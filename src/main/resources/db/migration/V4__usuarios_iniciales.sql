-- Gas El Volcán - Sprint 2: usuarios de prueba (mismas credenciales del front React).
--   admin@duocuc.cl   / admin1234   (ADMIN)
--   cliente@gmail.com / cliente123  (CLIENTE)

INSERT INTO usuarios (nombre, correo, contrasena, rol) VALUES
 ('Administrador El Volcán', 'admin@duocuc.cl',   '$2a$10$aKXYbb7Z3QV5R030vWBpmeXEFuZUnIcrRxOZwjXO11aCiUKfNjEC2', 'ADMIN'),
 ('Cliente Demo',            'cliente@gmail.com', '$2a$10$7Fv9h827sFoFsIrTsdKo9ubdjwBG0fWxpejtaNCS/AI2P336uS4qK', 'CLIENTE');
