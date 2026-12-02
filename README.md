# Huerto Hogar — Backend (Spring Boot + MySQL en AWS RDS)

API REST de la tienda Huerto Hogar. Evaluación de la unidad 3 de DSY1104 (Duoc UC).
El frontend en React vive en el repositorio `huertohogar-react`.

La base de datos es **MySQL**: en tu PC, un MySQL Server local que administras con MySQL Workbench;
en AWS, una base **RDS for MySQL**. El backend se despliega en una instancia **EC2** Ubuntu
(ver [DESPLIEGUE.md](DESPLIEGUE.md)).

```
React  →  Spring Boot (EC2)  →  MySQL (RDS)
```

## Requisitos

- Java 17 o superior (`java -version`)
- Maven 3.9 o un IDE que lo traiga (IntelliJ IDEA, VS Code con *Extension Pack for Java*)
- MySQL 8 (MySQL Server local, o la base de RDS) y MySQL Workbench para revisar las tablas

## Cómo ejecutarlo en tu PC

1. Enciende MySQL Server.
2. Desde esta carpeta, con la clave de tu usuario `root`:

```bash
# Windows (PowerShell)
$env:DB_CONTRASENA="tu_clave"; mvn spring-boot:run
# macOS / Linux
DB_CONTRASENA=tu_clave mvn spring-boot:run
```

La base `huertohogar` y sus tablas se crean solas la primera vez, y se cargan los 8 productos y las
3 cuentas de prueba. En MySQL Workbench aparecen en el esquema `huertohogar`.

**Contra la base de RDS** (desde tu PC, si la base tiene acceso público y tu IP está permitida):

```bash
$env:DB_URL="jdbc:mysql://ENDPOINT-RDS:3306/huertohogar?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago"
$env:DB_USUARIO="admin"; $env:DB_CONTRASENA="clave_de_rds"; mvn spring-boot:run
```

**Sin MySQL** (base en memoria, se borra al apagar):

```bash
mvn spring-boot:run "-Dspring-boot.run.profiles=h2"
```

Pruebas unitarias: `mvn test`

## Despliegue en AWS (EC2 + RDS)

Los pasos están en **[DESPLIEGUE.md](DESPLIEGUE.md)** y los archivos de configuración en `despliegue/`:
el servicio systemd (`huertohogar-backend.service`) y el sitio de Nginx (`nginx-huertohogar.conf`).

## Swagger

<http://localhost:8080/swagger-ui.html>

Para probar las rutas protegidas: ejecuta `POST /api/v1/auth/login`, copia el `accessToken`, presiona
**Authorize** y pégalo.

## Cuentas de prueba

| Correo | Contraseña | Rol |
|---|---|---|
| admin@duoc.cl | admin123 | ADMINISTRADOR |
| vendedor@duoc.cl | venta123 | VENDEDOR |
| cliente@gmail.com | cliente1 | CLIENTE |
| tomas.rojas@duoc.cl | venta456 | VENDEDOR |
| camila.fuentes@gmail.com | camila1 | CLIENTE |
| benjamin.castro@gmail.com | benja123 | CLIENTE |
| valentina.soto@duoc.cl | vale1234 | CLIENTE |
| carolina.perez@profesor.duoc.cl | profe123 | CLIENTE |

## Endpoints

| Método | Ruta | Quién puede | Qué hace |
|---|---|---|---|
| POST | `/api/v1/auth/registro` | Cualquiera | Crea una cuenta de cliente |
| POST | `/api/v1/auth/login` | Cualquiera | Devuelve `accessToken` y `refreshToken` |
| POST | `/api/v1/auth/refresh` | Cualquiera con refresh válido | Entrega tokens nuevos |
| POST | `/api/v1/auth/logout` | Con sesión | Anula todos los tokens del usuario |
| GET | `/api/v1/auth/yo` | Con sesión | Datos del usuario del token |
| GET | `/api/v1/productos` | Cualquiera | Lista el catálogo (`?categoria=frutas` opcional) |
| GET | `/api/v1/productos/{codigo}` | Cualquiera | Un producto |
| POST | `/api/v1/productos` | ADMINISTRADOR | Crea un producto |
| PUT | `/api/v1/productos/{codigo}` | ADMINISTRADOR | Actualiza un producto |
| DELETE | `/api/v1/productos/{codigo}` | ADMINISTRADOR | Elimina un producto sin ventas |
| GET | `/api/v1/categorias` | Cualquiera | Lista las categorías |
| POST | `/api/v1/pedidos` | ADMINISTRADOR, CLIENTE | Confirma el carrito |
| GET | `/api/v1/pedidos/mis-pedidos` | Con sesión | Historial propio |
| GET | `/api/v1/pedidos` | ADMINISTRADOR, VENDEDOR | Todos los pedidos |
| GET | `/api/v1/usuarios` | ADMINISTRADOR | Lista las cuentas |
| PUT | `/api/v1/usuarios/{id}/rol` | ADMINISTRADOR | Cambia el rol |
| DELETE | `/api/v1/usuarios/{id}` | ADMINISTRADOR | Elimina una cuenta sin pedidos |

Códigos de respuesta: `200` ok, `201` creado, `204` sin contenido, `400` datos inválidos,
`401` sin sesión o token vencido, `403` el rol no alcanza, `404` no existe, `409` regla de negocio.

## Estructura

```
src/main/java/cl/duoc/huertohogar/
├── HuertoHogarApplication.java   Punto de entrada
├── modelo/          Entidades JPA = tablas (Usuario, Producto, Categoria, Pedido, DetallePedido)
├── repositorio/     Interfaces JpaRepository = consultas a la base
├── servicio/        Lógica de negocio (reglas del cliente)
├── controlador/     Endpoints REST
├── dto/             Forma del JSON que entra y sale
├── seguridad/       JWT, filtro y reglas de acceso por rol
├── excepcion/       Errores propios y manejo global (@RestControllerAdvice)
└── config/          Swagger y datos iniciales
```

## Modelo de datos

```
categorias (codigo PK, nombre)
   1 ──< productos (codigo PK, nombre, categoria_codigo FK, precio, formato, stock, imagen)
                         1
                         │
usuarios (id PK, nombres, apellidos, correo UNIQUE, contrasena [BCrypt], rol, version_token)
   1 ──< pedidos (id PK, usuario_id FK, fecha, subtotal, envio, total)
            1 ──< detalle_pedido (id PK, pedido_id FK, producto_codigo FK, cantidad, precio_unitario, subtotal)
```
