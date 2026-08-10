# Guía de ejecución local — Multi eCommerce

Esta guía explica, paso a paso, cómo preparar el entorno y **visualizar en funcionamiento** el front-end, el back-end, la base de datos y las pruebas del proyecto **Multi**.

---

## Requisitos previos

Antes de comenzar, asegúrese de tener instalado:


| Herramienta                             | Uso                                     |
| --------------------------------------- | --------------------------------------- |
| **XAMPP**                               | MySQL/MariaDB + phpMyAdmin              |
| **Java 21**                             | Ejecución del back-end                  |
| **Maven 3.9+**                          | Compilar, probar y arrancar Spring Boot |
| Navegador (Chrome, Edge, Firefox, etc.) | Visualizar la aplicación                |


Verifique las versiones en una terminal:

```bash
java -version
mvn -version
```

---

## Paso 1 — Activar la base de datos (XAMPP)

1. Abra **XAMPP Control Panel**.
2. En la fila **MySQL**, pulse **Start**.
3. Confirme que el servicio queda en estado **Running** (puerto **3306**).

> Importante: no deje dos servidores MySQL distintos escuchando el mismo puerto 3306 al mismo tiempo.

### Verificar en phpMyAdmin

1. Abra el navegador en: [http://localhost/phpmyadmin](http://localhost/phpmyadmin)
2. Debe cargar el panel de administración de MySQL/MariaDB.
3. Usuario habitual de XAMPP: `root`
4. Contraseña habitual de XAMPP: *(vacía)*

---

## Paso 2 — Crear e importar la base de datos

1. En phpMyAdmin, vaya a la pestaña **Importar**.
2. Seleccione el archivo:
  `database/schema.sql`
3. Pulse **Continuar** / **Ejecutar**.
4. Verifique que aparezca la base de datos `**multi_ecommerce`**.
5. Dentro de esa base, confirme que existen tablas como:
  - `productos`
  - `clientes`
  - `usuarios`
  - `roles`
  - `pedidos`
  - `carrito_compras`
6. Abra la tabla `productos` y compruebe que hay registros (el script inserta 10 productos).

### Alternativa por consola

Desde la carpeta raíz del proyecto:

```bash
mysql -u root < database/schema.sql
```

Si su MySQL pide contraseña:

```bash
mysql -u root -p < database/schema.sql
```

### Cómo “ver” la base de datos ya ejecutada


| Qué ver             | Dónde                                                       |
| ------------------- | ----------------------------------------------------------- |
| Listado de bases    | phpMyAdmin → panel izquierdo                                |
| Tablas del proyecto | Seleccionar `multi_ecommerce`                               |
| Productos cargados  | Tabla `productos` → Examinar                                |
| Usuarios            | Tabla `usuarios` (el admin se crea al arrancar el back-end) |


---

## Paso 3 — Revisar la conexión del back-end

Archivo de configuración:

`backend/src/main/resources/application.yml`

Valores esperados para XAMPP:

- URL: `jdbc:mysql://localhost:3306/multi_ecommerce?...`
- Usuario: `root`
- Contraseña: vacía (configuración por defecto del proyecto)

Si su MySQL tiene otra contraseña, edite `spring.datasource.password` en ese archivo o defina la variable de entorno `DB_PASSWORD` antes de arrancar.

---

## Paso 4 — Arrancar el back-end (y el front-end integrado)

1. Abra una terminal.
2. Diríjase a la carpeta del back-end:

```bash
cd backend
```

1. Ejecute:

```bash
mvn spring-boot:run
```

1. Espere hasta ver en la consola un mensaje similar a:

```text
Started MultiEcommerceApplication
```

1. Si es el primer arranque correcto, también puede aparecer el mensaje de creación del administrador.

### Cómo “ver” el back-end ya ejecutado


| Prueba           | Acción                                                                           | Resultado esperado              |
| ---------------- | -------------------------------------------------------------------------------- | ------------------------------- |
| Health visual    | Abrir [http://localhost:8080](http://localhost:8080)                             | Carga la página de inicio       |
| API de productos | Abrir [http://localhost:8080/api/productos](http://localhost:8080/api/productos) | JSON con la lista de productos  |
| Consola Maven    | Revisar la terminal                                                              | Sin errores de conexión a MySQL |


Si aparece `Access denied for user 'root'@'localhost'`, revise la contraseña en `application.yml`.

Si aparece error de tablas o validación de esquema, vuelva al **Paso 2** e importe `schema.sql`.

---

## Paso 5 — Visualizar el front-end

Con el back-end en ejecución, abra el navegador:


| Pantalla      | URL                                                                                                                |
| ------------- | ------------------------------------------------------------------------------------------------------------------ |
| Inicio        | [http://localhost:8080](http://localhost:8080)                                                                     |
| Catálogo      | [http://localhost:8080/catalogo.html](http://localhost:8080/catalogo.html)                                         |
| Registro      | [http://localhost:8080/register.html](http://localhost:8080/register.html)                                         |
| Login         | [http://localhost:8080/login.html](http://localhost:8080/login.html)                                               |
| Panel usuario | [http://localhost:8080/user/dashboard.html](http://localhost:8080/user/dashboard.html) *(requiere sesión)*         |
| Panel admin   | [http://localhost:8080/admin/dashboard.html](http://localhost:8080/admin/dashboard.html) *(requiere sesión admin)* |


### Recorrido recomendado en pantalla

1. Entre a **Inicio** y revise el diseño y productos destacados.
2. Abra **Catálogo** y confirme que los productos vienen de la base de datos.
3. Cree una cuenta en **Registro**.
4. Verifique la redirección al **panel de usuario**.
5. Agregue un producto al carrito y avance a checkout.
6. Cierre sesión e inicie con el administrador:
  - Email: `admin@multi.store`  
  - Contraseña: `Admin123!`
7. Confirme el acceso al **dashboard de administración**.

---

## Paso 6 — Ejecutar y visualizar las pruebas

1. Abra una **nueva** terminal (puede dejar el servidor corriendo en la otra).
2. Ejecute:

```bash
cd backend
mvn test
```

1. Al finalizar debe aparecer algo similar a:

```text
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Dónde están los archivos de prueba

```
backend/src/test/java/com/multi/ecommerce/
├── mapper/EntityMapperTest.java
├── security/JwtTokenProviderTest.java
├── service/ProductoServiceTest.java
└── util/LoginAttemptServiceTest.java
```

### Cómo “ver” el resultado de las pruebas


| Forma          | Detalle                                    |
| -------------- | ------------------------------------------ |
| Consola        | Resumen `Tests run: 10... BUILD SUCCESS`   |
| Reportes Maven | Carpeta `backend/target/surefire-reports/` |


---

## Paso 7 — Checklist final de verificación

Marque cada ítem cuando lo haya comprobado:

- MySQL de XAMPP está en **Running**
- Existe la BD `multi_ecommerce` en phpMyAdmin
- La tabla `productos` tiene datos
- `mvn spring-boot:run` inicia sin errores
- [http://localhost:8080](http://localhost:8080) muestra el front-end
- [http://localhost:8080/api/productos](http://localhost:8080/api/productos) responde JSON
- Registro de usuario funciona
- Login de administrador funciona
- `mvn test` reporta 10 pruebas exitosas

---

## Orden resumido (versión corta)

1. Encender **MySQL** en XAMPP.
2. Importar `database/schema.sql` en phpMyAdmin.
3. Ejecutar `cd backend` → `mvn spring-boot:run`.
4. Abrir [http://localhost:8080](http://localhost:8080).
5. Probar catálogo, registro, login admin y paneles.
6. Ejecutar `mvn test` para validar las pruebas.

---

## Solución rápida de problemas


| Problema                      | Qué revisar                                                                                     |
| ----------------------------- | ----------------------------------------------------------------------------------------------- |
| No carga `localhost:8080`     | ¿Está corriendo `mvn spring-boot:run`?                                                          |
| Error de acceso a MySQL       | Contraseña en `application.yml` / usuario `root`                                                |
| Catálogo vacío o error de API | ¿Se importó `schema.sql`? ¿Hay productos en la BD?                                              |
| Login admin falla             | Arranque completo del back-end (crea el admin) y credenciales `admin@multi.store` / `Admin123!` |
| Puerto 3306 ocupado           | Detener otro MySQL o usar solo el de XAMPP                                                      |
| Puerto 8080 ocupado           | Cerrar la otra aplicación que use 8080 y volver a iniciar                                       |


---

## Referencia

Para la descripción académica del proyecto (objetivos, arquitectura, módulos y alcance), consulte el archivo **[README.md](./README.md)**.