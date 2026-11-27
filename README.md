# PetSalud Backend

## Descripción

PetSalud Backend es una aplicación desarrollada en Java y Spring Boot orientada a la gestión de servicios veterinarios.

El sistema proporciona una API REST para administrar usuarios, veterinarios, mascotas, citas médicas, expedientes clínicos y funcionalidades complementarias relacionadas con productos, ventas, notificaciones y recompensas.

La aplicación utiliza autenticación basada en JSON Web Tokens (JWT) para gestionar el acceso a los recursos protegidos.

## Tecnologías utilizadas

| Tecnología | Versión / Uso |
|---|---|
| Java | 17 |
| Spring Boot | 3.3.6 |
| Spring Web | API REST |
| Spring Security | Autenticación y autorización |
| Spring Data JPA | Persistencia de datos |
| Hibernate | ORM |
| MySQL | Base de datos |
| JWT (JJWT) | 0.13.0 |
| Lombok | Reducción de código repetitivo |
| Maven | Gestión de dependencias y compilación |
| JUnit / Spring Boot Test | Pruebas |
| TestNG | Framework de pruebas adicional |
| JaCoCo | Análisis de cobertura de código |

## Arquitectura del proyecto

El proyecto utiliza una arquitectura por capas, separando las responsabilidades de presentación, lógica de negocio y persistencia.

```text
src/main/java/com/petsalud/backendpetsalud/
│
├── configuration/    # Configuraciones generales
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

La estructura actual del proyecto contempla los siguientes módulos:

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

La aplicación utiliza Spring Security junto con JSON Web Tokens (JWT) para gestionar la autenticación y autorización.

La implementación contempla los siguientes componentes:

- `SecurityConfig`: configuración de seguridad y protección de endpoints.
- `JwtAuthFilter`: interceptación y validación de solicitudes autenticadas.
- `JwtUtils`: generación y validación de tokens.
- `UsuarioDetails`: representación de los datos de autenticación del usuario.
- `UsuarioDetailsService`: recuperación de usuarios para el proceso de autenticación.

Las solicitudes a recursos protegidos requieren las credenciales de autenticación correspondientes.

## Requisitos previos

Para ejecutar el proyecto se requiere:

- Java Development Kit (JDK) 17.
- MySQL.
- Maven o el Maven Wrapper incluido en el proyecto.

## Configuración

Antes de ejecutar la aplicación, es necesario configurar la conexión a la base de datos MySQL.

La configuración debe incluir:

- Dirección del servidor de base de datos.
- Puerto de conexión.
- Nombre de la base de datos.
- Usuario y contraseña de acceso.

También deben configurarse los parámetros necesarios para la gestión de tokens JWT.

## Ejecución

Desde la raíz del proyecto, ejecutar:

### Windows

```bash
mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
./mvnw spring-boot:run
```

También es posible compilar el proyecto mediante:

```bash
mvnw.cmd clean package
```

## Pruebas

El proyecto contempla pruebas unitarias y de integración para verificar el comportamiento de los servicios y controladores.

Para ejecutar la batería de pruebas:

```bash
mvnw.cmd test
```

### Cobertura de código

El proyecto utiliza JaCoCo para generar informes de cobertura.

Se establece un requisito mínimo del 80% de cobertura de líneas para las siguientes implementaciones de servicios:

- `VentaServiceImpl`
- `UsuarioServiceImpl`
- `CitaServiceImpl`
- `ExpedienteMedicoServiceImpl`

Para generar el informe de cobertura se puede ejecutar:

```bash
mvnw.cmd clean verify
```

El informe HTML de JaCoCo se genera en:

```text
target/site/jacoco/index.html
```

## Estado del proyecto

PetSalud Backend cuenta con una estructura modular basada en Spring Boot, persistencia mediante JPA, seguridad JWT y pruebas automatizadas.

El proyecto contempla módulos de gestión veterinaria y funcionalidades comerciales complementarias.

