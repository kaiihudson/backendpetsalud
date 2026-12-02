# PetSalud Backend

API REST para la gestión de servicios veterinarios: usuarios, veterinarios, mascotas, citas médicas, expedientes clínicos, productos, ventas, notificaciones y recompensas. Desarrollada con Java 17 y Spring Boot 3, con autenticación basada en JWT.

## Tecnologías utilizadas

| Tecnología | Versión | Propósito |
|---|---|---|
| Java | 17 | Lenguaje principal |
| Spring Boot | 3.3.6 | Framework base |
| Spring Web | — | API REST |
| Spring Security | — | Autenticación y autorización |
| Spring Data JPA | — | Persistencia de datos |
| Hibernate | — | ORM |
| MySQL | 8+ | Base de datos relacional |
| JJWT | 0.13.0 | Generación y validación de tokens JWT |
| Lombok | — | Reducción de código repetitivo |
| springdoc-openapi | 2.6.0 | Documentación OpenAPI / Swagger UI |
| Maven | — | Gestión de dependencias y compilación |
| JUnit / Spring Boot Test | — | Pruebas unitarias y de integración |
| JaCoCo | 0.8.16 | Análisis de cobertura de código |

## Arquitectura del proyecto

El proyecto utiliza una arquitectura por capas, separando las responsabilidades de presentación, lógica de negocio y persistencia.

```text
src/main/java/com/petsalud/backendpetsalud/
│
├── configuration/    # Configuraciones generales (OpenAPI, etc.)
│
├── controller/       # Controladores y endpoints REST
│
├── dto/              # Objetos de transferencia de datos
│
├── entity/           # Entidades del dominio
│
├── repository/       # Acceso y persistencia de datos
│
├── security/         # Autenticación y autorización JWT
│
└── service/          # Lógica de negocio
```

### Responsabilidades de las capas

- **Controller:** recibe las solicitudes HTTP y gestiona las respuestas de la API.
- **Service:** implementa las reglas y operaciones de negocio.
- **Repository:** proporciona acceso a los datos mediante Spring Data JPA.
- **Entity:** representa las entidades persistentes del sistema.
- **DTO:** permite transferir información entre las distintas capas y los consumidores de la API.
- **Security:** administra la autenticación, generación y validación de tokens JWT.
- **Configuration:** centraliza configuraciones generales de la aplicación.

## Funcionalidades principales

### Gestión veterinaria

- Administración de usuarios.
- Gestión de veterinarios.
- Registro y administración de mascotas.
- Gestión de citas médicas.
- Administración de expedientes médicos.

### Gestión comercial

- Administración de productos.
- Gestión de proveedores.
- Registro y administración de ventas.

### Funcionalidades complementarias

- Sistema de notificaciones.
- Gestión de recompensas.
- Administración de roles de usuario.

## Seguridad

La aplicación utiliza Spring Security junto con JSON Web Tokens (JWT) para gestionar la autenticación y autorización. La sesión es **stateless** y las contraseñas se almacenan con BCrypt.

La implementación contempla los siguientes componentes:

- `SecurityConfig`: configuración de seguridad y protección de endpoints.
- `JwtAuthFilter`: interceptación y validación de solicitudes autenticadas.
- `JwtUtils`: generación y validación de tokens.
- `UsuarioDetails`: representación de los datos de autenticación del usuario.
- `UsuarioDetailsService`: recuperación de usuarios para el proceso de autenticación.

### Roles

| Rol | Acceso principal |
|---|---|
| `ADMIN` | Acceso completo, gestión de usuarios, ventas, productos y expedientes. |
| `VETERINARIO` | Gestión de citas, expedientes, productos y ventas. |
| Usuario autenticado | Sus propias mascotas, citas y notificaciones. |

### Endpoints públicos

Los siguientes endpoints no requieren autenticación:

- `POST /api/login` — autenticación de usuarios.
- `POST /api/usuarios/registro` — registro de usuarios.
- `/swagger-ui/**`, `/swagger-ui.html`, `/v3/api-docs/**` — documentación OpenAPI.
- `/error` — manejo de errores.

> **Nota de seguridad:** actualmente el secreto JWT está definido de forma estática en `JwtUtils`. Antes de desplegar en producción debe migrarse a una variable de entorno o un gestor de secretos.

## Autenticación

### Login

```http
POST /api/login
Content-Type: application/json

{
  "username": "usuario",
  "password": "contraseña"
}
```

Respuesta exitosa (`200 OK`):

```json
{
  "accessToken": "eyJhbGciOi...",
  "tokenType": "Bearer",
  "username": "usuario"
}
```

### Uso del token

Incluya el token en el encabezado `Authorization` de cada solicitud protegida:

```http
Authorization: Bearer <accessToken>
```

El token tiene una validez de **1 hora**.

## Documentación de la API (Swagger UI)

El proyecto incluye springdoc-openapi. Con la aplicación en ejecución, la documentación interactiva está disponible en:

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

## Endpoints principales

| Recurso | Ruta base | Descripción |
|---|---|---|
| Login | `/api/login` | Autenticación y emisión de JWT (público) |
| Usuarios | `/api/usuarios` | Registro y administración de usuarios |
| Veterinarios | `/api/veterinario` | Información de veterinarios |
| Mascotas | `/api/mascotas` | Registro y consulta de mascotas |
| Citas | `/api/citas` | Agendamiento y consulta de citas médicas |
| Expedientes | `/api/expedientes` | Registros del expediente clínico |
| Productos | `/api/productos` | Catálogo de productos |
| Ventas | `/api/ventas` | Registro y consulta de ventas |
| Notificaciones | `/api/notificaciones` | Notificaciones por usuario |
| Recompensas | `/api/recompensas` | Programa de recompensas |

## Requisitos previos

- **JDK 17**
- **MySQL 8+**
- **Maven 3.9+** o el Maven Wrapper incluido en el proyecto

## Configuración

La configuración se realiza en `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/nombre_db?useSSL=false&allowPublicKeyRetrieval=true
spring.datasource.username=tu_usuario
spring.datasource.password=tu_contrasena
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.open-in-view=false
```

### Variables de entorno

Se recomienda no versionar credenciales. Puede sobreescribir la configuración mediante variables de entorno de Spring Boot:

```bash
export SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/petsalud_db
export SPRING_DATASOURCE_USERNAME=tu_usuario
export SPRING_DATASOURCE_PASSWORD=tu_contrasena
```

### Perfiles

Para separar configuración de desarrollo y producción, cree archivos `application-dev.properties` y `application-prod.properties`, y active el perfil al ejecutar:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Consideraciones para producción

- `spring.jpa.hibernate.ddl-auto=update` y `spring.jpa.show-sql=true` son adecuados solo para desarrollo. En producción use `validate` o `none` y desactive `show-sql`.
- El secreto JWT debe configurarse como variable de entorno, nunca en el código fuente.

## Ejecución

Desde la raíz del proyecto:

### Windows

```bash
mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
./mvnw spring-boot:run
```

### Compilar el proyecto

```bash
# Windows
mvnw.cmd clean package

# Linux / macOS
./mvnw clean package
```

La aplicación inicia por defecto en `http://localhost:8080`.

## Pruebas

El proyecto contempla pruebas unitarias y de integración para verificar el comportamiento de los servicios y controladores.

### Ejecutar pruebas

```bash
# Windows
mvnw.cmd test

# Linux / macOS
./mvnw test
```

### Cobertura de código

El proyecto utiliza JaCoCo para generar informes de cobertura. Se establece un requisito mínimo del **80% de cobertura de líneas** para las siguientes implementaciones de servicios:

- `VentaServiceImpl`
- `UsuarioServiceImpl`
- `CitaServiceImpl`
- `ExpedienteMedicoServiceImpl`

Para generar el informe de cobertura:

```bash
# Windows
mvnw.cmd clean verify

# Linux / macOS
./mvnw clean verify
```

El informe HTML de JaCoCo se genera en:

```text
target/site/jacoco/index.html
```

## Troubleshooting

- **Error de conexión a MySQL:** verifique que el servicio esté activo, que la base de datos exista y que las credenciales en `application.properties` sean correctas.
- **Puerto 8080 ocupado:** detenga el proceso que lo utiliza o cambie el puerto con `--server.port=8081`.
- **Error 401 en endpoints protegidos:** verifique que el token JWT sea válido y no haya expirado (1 hora de validez).
- **Tablas no creadas:** `ddl-auto=update` crea/actualiza el esquema automáticamente; si prefiere control manual, use migraciones con Flyway o Liquibase.

## Estado del proyecto

PetSalud Backend cuenta con una estructura modular basada en Spring Boot, persistencia mediante JPA, seguridad JWT, documentación OpenAPI y pruebas automatizadas con cobertura mínima exigida en los servicios principales.
