# Informe técnico — Módulos de software codificados y probados

**Evidencia:** GA7-220501096-AA2-EV02  
**Programa:** Análisis y Desarrollo de Software (ADSO)  
**Aprendiz:** Yenny Salas  
**Proyecto:** Ferretería El Tornillo — Gestión de Inventario  
**Repositorio:** <https://github.com/yennysalas1996-hue/YENNYSALAS_AA2_EV02>

---

## 1. Introducción

El presente informe describe el diseño, la implementación y la verificación del
módulo web **Gestión de Inventario** para la ferretería “El Tornillo”. El
módulo resuelve la necesidad de registrar, consultar, actualizar y eliminar
productos, controlar existencias mínimas y visualizar indicadores básicos del
inventario.

La solución se construyó con **Java 17**, **Jakarta Servlets**, **JSP**,
**JSTL**, **JDBC** y **H2**, y se empaqueta como un archivo **WAR** desplegable
en **Apache Tomcat 10.1**. El código fuente se gestiona con **Git** y se
acompaña de pruebas automatizadas y documentación técnica.

---

## 2. Objetivos

### 2.1 Objetivo general

Codificar y probar un módulo de software web que implemente operaciones CRUD
sobre un dominio real, utilizando formularios HTML procesados por servlets con
métodos GET y POST, vistas JSP y control de versiones con Git.

### 2.2 Objetivos específicos

1. Diseñar la estructura de datos y las clases del dominio de productos.
2. Implementar la capa de acceso a datos con JDBC y sentencias preparadas.
3. Implementar las reglas de negocio y las validaciones del formulario.
4. Construir las vistas JSP con elementos de JSP, JSTL y Expression Language.
5. Implementar formularios HTML con métodos **GET** (consultas y filtros) y
   **POST** (creación, edición, eliminación y autenticación).
6. Aplicar controles de seguridad: sesión, CSRF, hash de contraseñas y
   cabeceras HTTP.
7. Verificar el funcionamiento con pruebas unitarias y una prueba de
   integración HTTP completa.
8. Versionar el proyecto con Git y documentar su publicación.

---

## 3. Alcance

### 3.1 Incluido

- Inicio y cierre de sesión con credenciales.
- Protección de todas las rutas privadas.
- Panel con resumen del inventario.
- Catálogo con búsqueda, filtros, paginación y orden por nombre.
- Registro, consulta, edición y eliminación de productos.
- Validación de datos en cliente y servidor.
- Alertas de stock bajo.
- Persistencia en H2 con datos de demostración.
- Pruebas automatizadas y documentación.

### 3.2 Excluido

- Facturación, ventas, compras y proveedores.
- Gestión de múltiples usuarios desde la interfaz.
- Recuperación de contraseña por correo.
- Despliegue en un servidor de producción con HTTPS.
- Integración con sistemas externos.

Estas exclusiones no afectan el cumplimiento de la evidencia, cuyo foco es la
codificación y prueba de un módulo funcional.

---

## 4. Requerimientos y trazabilidad

| Requerimiento de la evidencia | Implementación | Evidencia |
|---|---|---|
| Formularios HTML procesados por servlets | `LoginServlet`, `ProductoSaveServlet`, `ProductoDeleteServlet` | `docs/evidencias/01-login.png`, `04-formulario-producto.png` |
| Uso del método GET | Búsqueda y filtros en `/productos`, formularios de consulta y edición | `03-listado-productos.png` |
| Uso del método POST | Login, guardar producto, eliminar producto y logout | `04-formulario-producto.png`, `06-validacion-servidor.png` |
| Elementos JSP | Directivas `page` y `taglib`, expresiones `${...}`, scriptlet, declaración `<%! %>`, expresión `<%= %>`, inclusiones `<%@ include %>` | Vistas en `src/main/webapp/WEB-INF/views` |
| Código organizado | Arquitectura en capas: model, dao, service, web | `docs/diagrama-clases.puml` |
| Pruebas | 14 pruebas unitarias + 1 prueba de integración HTTP | `docs/PLAN_DE_PRUEBAS.md` |
| Control de versiones | Repositorio Git con commits descriptivos | `ENLACE_REPOSITORIO.txt` |
| Archivo con enlace al repositorio | `ENLACE_REPOSITORIO.txt` | Raíz del proyecto |

---

## 5. Análisis del problema

La ferretería lleva el control de sus productos en hojas de cálculo, lo que
provoca:

- Dificultad para conocer existencias actuales.
- Falta de alertas cuando un producto está por agotarse.
- Errores de digitación y códigos duplicados.
- Poca trazabilidad de los cambios.
- Imposibilidad de consultar el catálogo desde un dispositivo móvil.

El módulo centraliza la información en una base de datos, valida los datos
antes de guardarlos y ofrece una interfaz sencilla y adaptable.

---

## 6. Diseño de la solución

### 6.1 Arquitectura en capas

```text
┌──────────────────────────────────────────────────────────┐
│ Presentación (JSP + JSTL + CSS + JavaScript)             │
│  - login.jsp, inicio.jsp, lista.jsp, formulario.jsp      │
│  - detalle.jsp, error/403.jsp, 404.jsp, 500.jsp          │
└──────────────────────────┬───────────────────────────────┘
                           │ HTTP GET / POST
┌──────────────────────────▼───────────────────────────────┐
│ Control (Servlets + Filtros)                             │
│  - LoginServlet, LogoutServlet, InicioServlet            │
│  - ProductoListServlet, ProductoFormServlet              │
│  - ProductoSaveServlet, ProductoDetailServlet            │
│  - ProductoDeleteServlet                                 │
│  - AuthFilter, EncodingFilter, SecurityHeadersFilter     │
└──────────────────────────┬───────────────────────────────┘
                           │
┌──────────────────────────▼───────────────────────────────┐
│ Negocio (Service)                                        │
│  - ProductoService: validación, CRUD, paginación         │
│  - UsuarioService: autenticación                         │
└──────────────────────────┬───────────────────────────────┘
                           │
┌──────────────────────────▼───────────────────────────────┐
│ Persistencia (DAO + JDBC)                                │
│  - JdbcProductoDAO, JdbcUsuarioDAO                       │
│  - PreparedStatement, try-with-resources                 │
└──────────────────────────┬───────────────────────────────┘
                           │
┌──────────────────────────▼───────────────────────────────┐
│ Datos (H2)                                               │
│  - usuarios, productos, índices y restricciones          │
└──────────────────────────────────────────────────────────┘
```

### 6.2 Decisiones de diseño

| Decisión | Justificación |
|---|---|
| Separar DAO, servicio y servlet | Facilita las pruebas, el mantenimiento y la sustitución de la base de datos. |
| Usar `PreparedStatement` | Evita inyección SQL y mejora el rendimiento de consultas repetidas. |
| Mantener las JSP en `WEB-INF/views` | Impide el acceso directo y obliga a pasar por el controlador. |
| Usar JSTL y Expression Language | Reduce scriptlets y evita salidas sin escapar. |
| Aplicar Post/Redirect/Get | Evita reenvíos del formulario al actualizar la página. |
| Usar tokens CSRF por sesión | Protege las operaciones que modifican datos. |
| Usar PBKDF2 con sal | Almacena contraseñas de forma segura, nunca en texto plano. |
| Inicializar H2 al arrancar | El proyecto funciona sin pasos manuales de instalación. |
| Incluir Maven Wrapper | Permite compilar sin instalar Maven globalmente. |

### 6.3 Flujo de una petición

1. El navegador envía una petición HTTP.
2. `EncodingFilter` fija UTF-8 para la petición y la respuesta.
3. `SecurityHeadersFilter` agrega cabeceras de seguridad.
4. `AuthFilter` verifica que exista un usuario en sesión para las rutas
   privadas.
5. El servlet lee los parámetros, valida y delega en el servicio.
6. El servicio aplica las reglas de negocio y llama al DAO.
7. El DAO ejecuta la sentencia SQL y devuelve el resultado.
8. El servlet guarda atributos en la petición y reenvía a la vista JSP.
9. La JSP genera el HTML y el navegador lo renderiza.

---

## 7. Implementación

### 7.1 Modelo de dominio

- `Producto`: id, código, nombre, descripción, categoría, precio, stock,
  stock mínimo, activo y fecha de registro.
- `Usuario`: id, nombre, correo, rol e iniciales.
- `FiltroProductos`: texto de búsqueda, categoría, estado, página y tamaño.
- `PaginaProductos`: elementos, página actual, tamaño y total.
- `ResumenInventario`: activos, inactivos, stock bajo y valor total.
- `Categorias`: catálogo cerrado de categorías válidas.

### 7.2 Acceso a datos

`JdbcProductoDAO` implementa:

- `crear`, `actualizar`, `eliminar` y `buscarPorId`.
- `buscar` con filtros dinámicos y paginación.
- `contar` para el total de resultados.
- `existeCodigo` para validar unicidad.
- `resumen`, `listarStockBajo` y `listarRecientes`.

Todas las consultas usan `PreparedStatement` y cierran recursos con
`try-with-resources`.

### 7.3 Reglas de negocio

`ProductoService` valida:

- Código obligatorio, de 3 a 20 caracteres, letras/números/guiones y único.
- Nombre obligatorio, entre 3 y 80 caracteres.
- Categoría obligatoria y perteneciente al catálogo.
- Precio obligatorio, no negativo y con máximo de 9.999.999,99.
- Stock y stock mínimo enteros, no negativos y con máximo de 1.000.000.
- Descripción de máximo 250 caracteres.

La validación se ejecuta tanto en el navegador (HTML5 + JavaScript) como en el
servidor, de modo que no se puede omitir desactivando JavaScript.

### 7.4 Vistas JSP

Se utilizan los siguientes elementos de JSP:

- **Directivas:** `<%@ page ... %>` y `<%@ taglib ... %>`.
- **Expresiones EL:** `${producto.nombre}`, `${sessionScope.usuario.nombre}`.
- **JSTL:** `<c:if>`, `<c:choose>`, `<c:forEach>`, `<c:url>`, `<fmt:formatNumber>`.
- **Scriptlet:** usado de forma controlada en `footer.jspf` para obtener la
  información del servidor.
- **Declaración:** `<%! private String fechaDelServidor() { ... } %>`.
- **Expresión JSP:** `<%= application.getServerInfo() %>` y
  `<%= fechaDelServidor() %>`.
- **Inclusión estática:** `<%@ include file="../layout/header.jspf" %>`.
- **Comentario JSP:** `<%-- ... --%>`.

### 7.5 Formularios GET y POST

**GET** se usa para operaciones de lectura:

- `/productos?q=...&categoria=...&estado=...&pagina=...`
- `/productos/detalle?id=...`
- `/productos/editar?id=...`

**POST** se usa para operaciones que cambian estado:

- `/login` con correo y contraseña.
- `/productos/guardar` con los datos del producto.
- `/productos/eliminar` con el id y el token CSRF.
- `/logout` con el token CSRF.

---

## 8. Seguridad

| Control | Implementación |
|---|---|
| Autenticación | Sesión HTTP creada en `LoginServlet`; el usuario se guarda en `sessionScope.usuario`. |
| Autorización básica | `AuthFilter` redirige al login cuando no hay sesión. |
| CSRF | Token aleatorio por sesión (`Csrf`), enviado en un campo oculto y verificado en cada POST. |
| Contraseñas | PBKDF2-HMAC-SHA256, 210.000 iteraciones, sal aleatoria de 16 bytes y comparación en tiempo constante. |
| Inyección SQL | `PreparedStatement` con parámetros en todas las consultas. |
| XSS | Salida con `fn:escapeXml` y JSTL; los mensajes se escapan. |
| Clickjacking | Cabecera `X-Frame-Options: DENY`. |
| Sniffing | Cabecera `X-Content-Type-Options: nosniff`. |
| Política de contenido | CSP restrictiva que permite solo recursos propios. |
| Cookies | `HttpOnly` y `SameSite=Lax`. |
| Sesión | Expiración de 30 minutos y seguimiento por cookie. |
| Errores | Páginas 403, 404 y 500 sin trazas internas. |

---

## 9. Base de datos

El modelo se compone de dos tablas:

- `usuarios`: credenciales y rol.
- `productos`: catálogo y existencias.

El script `schema.sql` es idempotente y se ejecuta al iniciar la aplicación.
`seed-productos.sql` carga 14 productos de demostración solo si la tabla está
vacía. El detalle completo está en
[`MODELO_BASE_DATOS.md`](MODELO_BASE_DATOS.md).

---

## 10. Pruebas realizadas

### 10.1 Pruebas unitarias

Se ejecutaron 14 pruebas con JUnit 5:

- **PasswordHasherTest (3):** hash y verificación, sal aleatoria, rechazo de
  claves incorrectas.
- **ProductoServiceTest (7):** validación de código, nombre, categoría, precio,
  stock, descripción y paginación.
- **UsuarioServiceTest (4):** autenticación correcta, correo inexistente,
  contraseña incorrecta y usuario inactivo.

### 10.2 Prueba de integración

`WebAppIT` despliega el WAR en Tomcat embebido y recorre por HTTP:

1. Redirección al login sin sesión.
2. Credenciales incorrectas → 401.
3. Login correcto → 302 a `/inicio`.
4. Panel con indicadores.
5. Listado y búsqueda con filtros GET.
6. Formulario de creación.
7. Validación del servidor → 422.
8. Creación correcta → 302.
9. Edición y actualización.
10. Detalle del producto.
11. Eliminación con CSRF → 302.
12. POST con CSRF inválido → 403.
13. Logout y nueva protección de rutas.

### 10.3 Resultado

```text
Tests run: 14, Failures: 0, Errors: 0, Skipped: 0   (unitarias)
Tests run:  1, Failures: 0, Errors: 0, Skipped: 0   (integración)
BUILD SUCCESS
```

El detalle de casos y evidencias está en
[`PLAN_DE_PRUEBAS.md`](PLAN_DE_PRUEBAS.md).

---

## 11. Despliegue

1. Compilar: `mvnw.cmd clean verify`.
2. Copiar `target/gestion-inventario.war` a `%CATALINA_HOME%\webapps`.
3. Definir `JAVA_HOME` y ejecutar `startup.bat`.
4. Abrir `http://localhost:8080/gestion-inventario/`.
5. Ingresar con `admin@ferreteria.co` / `Admin123*`.

La aplicación también se probó con Tomcat 10.1.34 real y con Tomcat embebido
durante las pruebas automatizadas.

---

## 12. Conclusiones

- Se implementó un módulo web funcional que cubre el ciclo CRUD completo de
  productos.
- Los formularios HTML se procesan con servlets mediante GET y POST, cumpliendo
  el requisito central de la evidencia.
- Las vistas JSP utilizan directivas, EL, JSTL, scriptlet, declaración y
  expresión, demostrando el uso de los elementos solicitados.
- La separación en capas facilita el mantenimiento y las pruebas.
- Las 15 pruebas automatizadas finalizaron sin fallos.
- El proyecto queda versionado con Git y documentado para su publicación y
  entrega.

---

## 13. Recomendaciones y trabajo futuro

- Migrar la autenticación a un proveedor de identidad o agregar roles con
  permisos diferenciados.
- Incorporar auditoría de cambios y historial de movimientos de inventario.
- Añadir exportación a PDF/Excel y carga masiva desde CSV.
- Implementar HTTPS y despliegue en un servidor en la nube.
- Agregar pruebas de interfaz con Selenium o Playwright.
- Incluir un módulo de ventas que descuente existencias automáticamente.

---

## 14. Anexos

- [`CASOS_DE_USO.md`](CASOS_DE_USO.md)
- [`PLAN_DE_PRUEBAS.md`](PLAN_DE_PRUEBAS.md)
- [`MODELO_BASE_DATOS.md`](MODELO_BASE_DATOS.md)
- [`diagrama-clases.puml`](diagrama-clases.puml)
- [`evidencias/`](evidencias/)
