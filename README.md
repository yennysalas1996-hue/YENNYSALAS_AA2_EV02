# Ferretería El Tornillo — Gestión de Inventario

Módulo web de gestión de productos desarrollado como evidencia de aprendizaje
**GA7-220501096-AA2-EV02 — “Módulos de software codificados y probados”** del
programa **Análisis y Desarrollo de Software (ADSO)** del **SENA**.

El sistema permite autenticarse, consultar un tablero con indicadores del
inventario y administrar el catálogo de productos mediante formularios HTML
procesados por servlets con métodos **GET** y **POST**, usando **JSP** para la
capa de presentación.

---

## 1. Datos de la evidencia

| Campo | Valor |
|---|---|
| Evidencia | GA7-220501096-AA2-EV02 |
| Nombre | Módulos de software codificados y probados |
| Programa | Análisis y Desarrollo de Software (ADSO) |
| Aprendiz | Yenny Salas |
| Repositorio | <https://github.com/yennysalas1996-hue/YENNYSALAS_AA2_EV02> |
| Entrega | Carpeta comprimida `YENNYSALAS_AA2_EV02.zip` |

> El repositorio está publicado y sincronizado en GitHub. El enlace también está
> consignado en [`ENLACE_REPOSITORIO.txt`](ENLACE_REPOSITORIO.txt). La guía de
> publicación y actualización está en
> [`docs/COMO_PUBLICAR.md`](docs/COMO_PUBLICAR.md).

---

## 2. Funcionalidades

- **Autenticación** con correo y contraseña, sesión HTTP y cierre de sesión.
- **Protección de rutas privadas** mediante un filtro de autenticación.
- **Panel de control** con productos activos, stock bajo, valor del inventario,
  productos inactivos, alertas y últimos registros.
- **Catálogo de productos** con búsqueda por código/nombre/descripción, filtros
  por categoría y estado, y paginación de 8 registros por página.
- **CRUD completo**: crear, consultar, editar y eliminar productos.
- **Formulario HTML** con validación en cliente y en servidor.
- **Alertas de stock bajo** calculadas a partir del stock mínimo.
- **Mensajes flash** con patrón Post/Redirect/Get (PRG).
- **Seguridad**: tokens CSRF, hash de contraseñas PBKDF2-HMAC-SHA256, cookies
  `HttpOnly`, cabeceras de seguridad y política CSP.
- **Diseño responsive** con CSS propio y una vista adaptada a móviles.
- **Persistencia** en base de datos H2 embebida, con esquema y datos de
  demostración creados automáticamente al iniciar.

---

## 3. Tecnologías utilizadas

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Web | Jakarta Servlet 6.0, JSP 3.1, JSTL 3.0 |
| Servidor | Apache Tomcat 10.1.34 |
| Persistencia | JDBC + H2 2.3.232 (archivo local) |
| Construcción | Maven 3.9.14 (Maven Wrapper incluido) |
| Pruebas | JUnit 5.11.4, Tomcat embebido |
| Frontend | HTML5, CSS3, JavaScript sin frameworks |
| Control de versiones | Git |

---

## 4. Arquitectura

El proyecto aplica una arquitectura en capas:

```text
Navegador
   │  HTML / formularios GET y POST
   ▼
Servlets + Filtros (web)
   │  validación de sesión, CSRF, codificación y cabeceras
   ▼
Servicios (service)
   │  reglas de negocio y validaciones
   ▼
DAO (dao)  ──►  JDBC + PreparedStatement
   │
   ▼
H2 (archivo local)
```

Las vistas JSP viven en `WEB-INF/views`, por lo que no son accesibles
directamente desde el navegador: siempre se invocan desde un servlet.

### Estructura del proyecto

```text
YENNYSALAS_AA2_EV02/
├── .mvn/wrapper/                 Configuración del Maven Wrapper
├── docs/
│   ├── evidencias/               Capturas de pantalla
│   ├── CASOS_DE_USO.md
│   ├── COMO_PUBLICAR.md
│   ├── INFORME_TECNICO.md
│   ├── MODELO_BASE_DATOS.md
│   ├── PLAN_DE_PRUEBAS.md
│   └── diagrama-clases.puml
├── src/main/java/co/sena/adso/inventario/
│   ├── config/                   Arranque, base de datos, datos iniciales
│   ├── dao/                      Acceso a datos con JDBC
│   ├── model/                    Producto, Usuario, filtros, paginación
│   ├── security/                 CSRF y hash de contraseñas
│   ├── service/                  Reglas de negocio
│   └── web/                      Servlets y filtros
├── src/main/resources/db/        schema.sql y seed-productos.sql
├── src/main/webapp/
│   ├── css/estilos.css
│   ├── js/app.js
│   ├── img/favicon.svg
│   └── WEB-INF/
│       ├── web.xml
│       └── views/                JSP y fragmentos JSPF
├── src/test/java/                Pruebas unitarias y de integración
├── .gitattributes
├── .gitignore
├── ENLACE_REPOSITORIO.txt
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

---

## 5. Requisitos

- **JDK 17** o superior (`java -version`).
- **Apache Tomcat 10.1** (Jakarta EE 10). No funciona en Tomcat 9.
- Maven **no es obligatorio**: el proyecto incluye `mvnw` / `mvnw.cmd`.
- Puerto libre: `8080` (configurable en Tomcat).

---

## 6. Cómo compilar y ejecutar

### 6.1 Compilar y ejecutar las pruebas

En Windows:

```bat
mvnw.cmd clean verify
```

En Linux / macOS:

```bash
./mvnw clean verify
```

El comando compila, ejecuta las **14 pruebas unitarias**, empaqueta el WAR y
ejecuta la **prueba de integración HTTP** sobre Tomcat embebido.

El WAR se genera en:

```text
target/gestion-inventario.war
```

### 6.2 Desplegar en Tomcat 10.1

1. Copiar `target/gestion-inventario.war` en la carpeta `webapps` de Tomcat.
2. Iniciar Tomcat:

   ```bat
   set JAVA_HOME=C:\Program Files\Java\jdk-17
   %CATALINA_HOME%\bin\startup.bat
   ```

3. Abrir en el navegador:

   ```text
   http://localhost:8080/gestion-inventario/
   ```

### 6.3 Credenciales de demostración

| Usuario | Contraseña | Rol |
|---|---|---|
| `admin@ferreteria.co` | `Admin123*` | Administrador |

La contraseña se almacena cifrada con PBKDF2; el usuario administrador se crea
automáticamente la primera vez que arranca la aplicación.

### 6.4 Configuración de la base de datos

Por defecto H2 guarda los datos en:

```text
%USERPROFILE%\inventario-ferreteria\inventario.mv.db
```

Se puede cambiar con la variable de entorno `DB_URL` o con la propiedad de
sistema `inventario.db.url`, por ejemplo:

```bat
set DB_URL=jdbc:h2:mem:inventario;DB_CLOSE_DELAY=-1
```

Para reiniciar los datos de demostración basta con detener la aplicación, borrar
el archivo `inventario.mv.db` y volver a iniciar.

---

## 7. Rutas y formularios

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/login` | Muestra el formulario de ingreso. |
| POST | `/login` | Valida las credenciales y crea la sesión. |
| POST | `/logout` | Cierra la sesión (requiere token CSRF). |
| GET | `/inicio` | Panel con indicadores y alertas. |
| GET | `/productos` | Catálogo con `q`, `categoria`, `estado` y `pagina`. |
| GET | `/productos/nuevo` | Formulario de creación. |
| GET | `/productos/editar?id=` | Formulario de edición. |
| POST | `/productos/guardar` | Crea o actualiza un producto. |
| GET | `/productos/detalle?id=` | Ficha detallada del producto. |
| POST | `/productos/eliminar` | Elimina un producto (requiere CSRF). |

Ejemplos de formularios HTML:

```html
<!-- GET: búsqueda y filtros -->
<form method="get" action="${ctx}/productos">
  <input type="search" name="q" placeholder="Código, nombre o descripción">
  <select name="categoria">...</select>
  <select name="estado">...</select>
  <button type="submit">Filtrar</button>
</form>

<!-- POST: creación y edición -->
<form method="post" action="${ctx}/productos/guardar">
  <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}">
  ...
  <button type="submit">Guardar producto</button>
</form>
```

---

## 8. Pruebas

Resultado de la última ejecución de `mvnw verify`:

| Conjunto | Pruebas | Resultado |
|---|---:|---|
| `PasswordHasherTest` | 3 | ✅ |
| `ProductoServiceTest` | 7 | ✅ |
| `UsuarioServiceTest` | 4 | ✅ |
| `WebAppIT` (integración HTTP) | 1 | ✅ |
| **Total** | **15** | **BUILD SUCCESS** |

La prueba de integración despliega el WAR en Tomcat embebido y verifica el
flujo completo: login, panel, listado, búsqueda, creación, validación,
edición, detalle, eliminación, rechazo de CSRF inválido y cierre de sesión.

El detalle de casos, datos y evidencias está en
[`docs/PLAN_DE_PRUEBAS.md`](docs/PLAN_DE_PRUEBAS.md).

---

## 9. Evidencias

Capturas generadas sobre la aplicación en ejecución:

| Archivo | Contenido |
|---|---|
| [`01-login.png`](docs/evidencias/01-login.png) | Formulario de ingreso. |
| [`02-panel.png`](docs/evidencias/02-panel.png) | Panel con indicadores y alertas. |
| [`03-listado-productos.png`](docs/evidencias/03-listado-productos.png) | Catálogo con filtros y paginación. |
| [`04-formulario-producto.png`](docs/evidencias/04-formulario-producto.png) | Formulario de creación. |
| [`05-detalle-producto.png`](docs/evidencias/05-detalle-producto.png) | Ficha de producto. |
| [`06-validacion-servidor.png`](docs/evidencias/06-validacion-servidor.png) | Validación del lado del servidor. |
| [`07-vista-movil.png`](docs/evidencias/07-vista-movil.png) | Catálogo en vista móvil. |
| [`08-formulario-movil.png`](docs/evidencias/08-formulario-movil.png) | Formulario en vista móvil. |

---

## 10. Documentación adicional

- [Informe técnico](docs/INFORME_TECNICO.md)
- [Casos de uso](docs/CASOS_DE_USO.md)
- [Plan de pruebas](docs/PLAN_DE_PRUEBAS.md)
- [Modelo de base de datos](docs/MODELO_BASE_DATOS.md)
- [Diagrama de clases (PlantUML)](docs/diagrama-clases.puml)
- [Cómo publicar el repositorio](docs/COMO_PUBLICAR.md)
- [Historial de versiones](docs/HISTORIAL_GIT.txt)

---

## 11. Autor

**Yenny Salas**  
Programa ADSO — SENA  
GitHub: [@yennysalas1996-hue](https://github.com/yennysalas1996-hue)

Proyecto desarrollado con fines académicos.
