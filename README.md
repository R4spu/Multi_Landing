# Multi — eCommerce de camisetas anime

Proyecto académico de desarrollo de software orientado a la construcción de una tienda en línea para la marca **Multi**, especializada en camisetas con temática anime. La solución integra interfaz web, servicios REST y persistencia en base de datos relacional.

---

## 1. Descripción general

**Multi** permite a los usuarios explorar un catálogo de productos, registrarse, iniciar sesión, gestionar un carrito de compras, realizar pedidos y consultar su historial. Adicionalmente, incluye un módulo de administración para la supervisión de productos, clientes y pedidos.

El sistema está pensado como una aplicación **full-stack** de entrega final, con separación clara entre:

- **Capa de presentación** (front-end)
- **Capa de negocio y API** (back-end)
- **Capa de datos** (MySQL / MariaDB)

---

## 2. Objetivos

- Implementar un eCommerce funcional de punta a punta.
- Aplicar autenticación y autorización mediante JWT.
- Modelar y persistir entidades de negocio en una base de datos relacional.
- Exponer una API REST consumida por el front-end.
- Diferenciar roles de **usuario** y **administrador**.
- Validar la lógica crítica del back-end mediante pruebas unitarias.

---

## 3. Tecnologías utilizadas

| Capa | Tecnología |
|------|------------|
| Front-end | HTML5, CSS3, JavaScript (ES6+) |
| Back-end | Java 21, Spring Boot 3.2.5 |
| Seguridad | Spring Security, JWT (JJWT 0.12.5) |
| Persistencia | Spring Data JPA, Hibernate |
| Base de datos | MySQL / MariaDB (XAMPP) |
| Build | Maven |
| Pruebas | JUnit 5, Mockito |

---

## 4. Arquitectura

```
Navegador (HTML/CSS/JS)
        │
        │  HTTP  localhost:8080
        ▼
Spring Boot (API REST + archivos estáticos)
        │
        │  JDBC
        ▼
MySQL / MariaDB  —  base de datos multi_ecommerce  (puerto 3306)
```

Características de la arquitectura:

- El front-end se sirve desde el mismo servidor Spring Boot (`resources/static`).
- Front-end y API comparten el mismo origen (`http://localhost:8080`), lo que simplifica el consumo de endpoints.
- Autenticación **stateless** con tokens JWT almacenados en el navegador.
- Persistencia con `ddl-auto: validate`: el esquema se crea a partir de `database/schema.sql`.

---

## 5. Estructura del repositorio

```
multi-landing/
├── README.md                      # Documentación general del proyecto
├── GUIA-EJECUCION-LOCAL.md        # Instrucciones para ejecución local
├── database/
│   └── schema.sql                 # Script de creación e inserción inicial
├── backend/
│   ├── pom.xml                    # Dependencias Maven
│   └── src/
│       ├── main/java/com/multi/ecommerce/
│       │   ├── config/            # Seguridad, web e inicialización
│       │   ├── controller/        # Endpoints REST
│       │   ├── service/           # Lógica de negocio
│       │   ├── repository/        # Acceso a datos
│       │   ├── entity/            # Entidades JPA
│       │   ├── dto/               # Objetos de transferencia
│       │   ├── mapper/            # Conversión entidad ↔ DTO
│       │   ├── security/          # JWT y detalles de usuario
│       │   ├── exception/         # Manejo de errores
│       │   └── util/              # Utilidades (bloqueo de login)
│       ├── main/resources/
│       │   ├── application.yml    # Configuración (BD, JWT, puerto)
│       │   └── static/            # Front-end (HTML, CSS, JS)
│       └── test/java/             # Pruebas unitarias
```

---

## 6. Front-end

### 6.1 Ubicación

`backend/src/main/resources/static/`

### 6.2 Vistas principales

| Vista | Descripción |
|-------|-------------|
| `index.html` | Página de inicio / landing |
| `catalogo.html` | Listado de productos |
| `login.html` / `register.html` | Autenticación y registro |
| `checkout.html` | Finalización de compra |
| `perfil.html` / `pedidos.html` | Perfil e historial del cliente |
| `user/dashboard.html` | Panel del usuario autenticado |
| `admin/dashboard.html` | Panel del administrador |
| `admin/productos.html` | Gestión de productos |
| `admin/pedidos.html` | Gestión de pedidos |
| `admin/clientes.html` | Consulta de clientes |

### 6.3 Scripts

| Archivo | Responsabilidad |
|---------|-----------------|
| `js/api.js` | Comunicación con la API y manejo de sesión |
| `js/app.js` | Renderizado del catálogo |
| `js/cart.js` | Carrito de compras |
| `js/login.js` / `js/register.js` | Formularios de acceso |
| `js/checkout.js` | Proceso de pedido |
| `js/profile.js` | Perfil y pedidos del usuario |
| `js/admin.js` / `js/user.js` | Paneles por rol |
| `css/brand.css` | Identidad visual de la marca |

### 6.4 Identidad visual

- Color primario: `#fca311`
- Tipografía de marca: Pacifico
- Tipografía de texto: Montserrat

---

## 7. Back-end

### 7.1 Organización

El back-end sigue una arquitectura por capas:

1. **Controller** — recepción de peticiones HTTP  
2. **Service** — reglas de negocio  
3. **Repository** — acceso a base de datos  
4. **Entity / DTO / Mapper** — modelado y transferencia de datos  

### 7.2 API REST (resumen)

| Recurso | Rutas principales | Acceso |
|---------|-------------------|--------|
| Auth | `POST /api/auth/register`, `POST /api/auth/login` | Público |
| Productos | `GET /api/productos`, CRUD admin | Lectura pública / escritura admin |
| Carrito | `GET/POST/PUT/DELETE /api/carrito/**` | Usuario autenticado |
| Pedidos | `POST /api/pedidos/checkout`, `GET /api/pedidos/mis-pedidos` | Usuario autenticado |
| Cliente | `GET/PUT /api/clientes/perfil` | Usuario autenticado |
| Admin | `GET /api/admin/dashboard`, clientes, pedidos | Administrador |

### 7.3 Seguridad

- Autenticación con **JWT**.
- Roles: `ROLE_USER` y `ROLE_ADMIN`.
- Protección ante intentos fallidos de login (bloqueo temporal tras 5 intentos).
- Contraseñas almacenadas con **BCrypt**.

### 7.4 Configuración

Archivo: `backend/src/main/resources/application.yml`

- Puerto de la aplicación: **8080**
- Base de datos: `jdbc:mysql://localhost:3306/multi_ecommerce`
- Usuario por defecto: `root`
- Contraseña por defecto (XAMPP): vacía  
  (ajustable según el entorno local)

Al iniciar la aplicación se asegura la existencia de roles y, si corresponde, se crea el usuario administrador inicial.

---

## 8. Base de datos

### 8.1 Script

`database/schema.sql`

### 8.2 Tablas principales

| Tabla | Descripción |
|-------|-------------|
| `productos` | Catálogo de camisetas |
| `clientes` | Datos del cliente |
| `carrito_compras` / `carrito_items` | Carrito por cliente |
| `pedidos` / `pedido_detalles` | Pedidos y su detalle |
| `roles` / `usuarios` | Autenticación y autorización |
| `password_reset_tokens` | Soporte para recuperación de contraseña |

### 8.3 Datos iniciales

El script incluye roles, clientes de ejemplo y **10 productos**.  
El administrador se crea al arrancar el back-end si aún no existe.

---

## 9. Roles y credenciales de demostración

| Rol | Email | Contraseña | Destino tras login |
|-----|-------|------------|--------------------|
| Administrador | `admin@multi.store` | `Admin123!` | `/admin/dashboard.html` |
| Usuario | (registro en `/register.html`) | Definida por el usuario | `/user/dashboard.html` |

---

## 10. Flujos funcionales

1. **Registro:** el sistema crea cliente, usuario (`ROLE_USER`) y carrito asociado.  
2. **Login:** valida credenciales y emite JWT; redirige según el rol.  
3. **Compra:** el usuario agrega productos al carrito, confirma en checkout y consulta pedidos.  
4. **Administración:** el admin consulta métricas, gestiona productos y estados de pedidos.

---

## 11. Pruebas

Se implementaron **10 pruebas unitarias** con JUnit 5, ubicadas en:

`backend/src/test/java/com/multi/ecommerce/`

| Clase | Enfoque |
|-------|---------|
| `LoginAttemptServiceTest` | Bloqueo por intentos fallidos |
| `ProductoServiceTest` | Lógica de productos |
| `JwtTokenProviderTest` | Generación y validación de JWT |
| `EntityMapperTest` | Mapeo entidad → DTO |

Ejecución:

```bash
cd backend
mvn test
```

---

## 12. Requisitos del entorno

- Java 21
- Maven 3.9 o superior
- XAMPP (MySQL/MariaDB) en el puerto **3306**
- Navegador web actualizado

Para el detalle de instalación, arranque y verificación visual de cada componente, consultar:

**[GUIA-EJECUCION-LOCAL.md](./GUIA-EJECUCION-LOCAL.md)**

---

## 13. Alcance académico

Este proyecto evidencia la integración de:

- Diseño e implementación de interfaz web responsive
- Desarrollo de API REST con Spring Boot
- Modelado relacional y persistencia con JPA
- Seguridad basada en tokens
- Separación de responsabilidades por capas
- Pruebas unitarias sobre componentes críticos

---

## 14. Autores / entrega

Proyecto universitario — marca **Multi**  
Módulo eCommerce (front-end, back-end y base de datos)
