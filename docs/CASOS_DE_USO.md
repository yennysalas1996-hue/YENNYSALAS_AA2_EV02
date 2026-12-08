# Casos de uso — Gestión de Inventario Ferretería El Tornillo

**Evidencia:** GA7-220501096-AA2-EV02  
**Proyecto:** Ferretería El Tornillo — Gestión de Inventario

---

## 1. Actores

| Actor | Descripción |
|---|---|
| **Administrador** | Usuario autenticado que consulta el panel y administra el catálogo de productos. |
| **Visitante** | Persona sin sesión que solo puede acceder al formulario de ingreso. |
| **Sistema** | Componente automático que inicializa la base de datos, valida datos y calcula indicadores. |

---

## 2. Diagrama general de casos de uso

```text
                         ┌──────────────────────────────┐
                         │  Gestión de Inventario       │
                         │                              │
  ┌────────────┐         │  (CU-01) Iniciar sesión      │
  │ Visitante  │────────▶│  (CU-02) Consultar panel     │
  └────────────┘         │  (CU-03) Listar y filtrar    │
                         │  (CU-04) Registrar producto  │
  ┌────────────┐         │  (CU-05) Editar producto     │
  │Administrador│────────▶│  (CU-06) Ver detalle         │
  └────────────┘         │  (CU-07) Eliminar producto   │
                         │  (CU-08) Cerrar sesión       │
                         └──────────────────────────────┘
```

---

## 3. CU-01 — Iniciar sesión

| Campo | Descripción |
|---|---|
| **Código** | CU-01 |
| **Actor** | Visitante |
| **Objetivo** | Acceder al sistema con credenciales válidas. |
| **Precondición** | El usuario existe, está activo y la aplicación está en ejecución. |
| **Postcondición** | Se crea una sesión con el usuario autenticado y se redirige al panel. |
| **Ruta** | `GET /login` → `POST /login` |

### Flujo principal

1. El visitante abre `/login`.
2. El sistema muestra el formulario con correo, contraseña y token CSRF.
3. El visitante escribe `admin@ferreteria.co` y `Admin123*`.
4. El visitante envía el formulario por **POST**.
5. El sistema valida el token CSRF, busca el usuario y verifica la contraseña
   con PBKDF2.
6. El sistema crea la sesión, guarda el usuario y redirige a `/inicio`.

### Flujos alternativos

- **A1. Campos vacíos:** el sistema muestra “Escriba el correo y la contraseña”.
- **A2. Credenciales incorrectas:** responde 401 y muestra “Correo o contraseña
  incorrectos”.
- **A3. Usuario inactivo:** se rechaza el ingreso con el mismo mensaje genérico.
- **A4. Token CSRF inválido:** responde 403.

### Reglas

- El correo se normaliza a minúsculas y se recorta.
- No se revela si el correo existe o no.
- La contraseña nunca se almacena ni se registra en texto plano.

### Evidencia

`docs/evidencias/01-login.png`

---

## 4. CU-02 — Consultar el panel

| Campo | Descripción |
|---|---|
| **Código** | CU-02 |
| **Actor** | Administrador |
| **Objetivo** | Conocer el estado general del inventario. |
| **Precondición** | Sesión activa. |
| **Postcondición** | Se muestran indicadores y listas de apoyo. |
| **Ruta** | `GET /inicio` |

### Flujo principal

1. El administrador ingresa o hace clic en “Panel”.
2. El sistema consulta productos activos, inactivos, stock bajo y valor total.
3. El sistema muestra cuatro tarjetas de indicadores.
4. El sistema lista los productos con stock bajo y los últimos registros.
5. El administrador puede navegar al catálogo o crear un producto.

### Reglas

- Un producto está en stock bajo cuando `stock <= stock_minimo` y está activo.
- El valor del inventario se calcula como `SUM(precio * stock)` de todos los
  productos registrados, incluidos los inactivos que aún tienen existencias.
- Solo se muestran hasta 5 productos en cada lista del panel.

### Evidencia

`docs/evidencias/02-panel.png`

---

## 5. CU-03 — Listar, buscar y filtrar productos

| Campo | Descripción |
|---|---|
| **Código** | CU-03 |
| **Actor** | Administrador |
| **Objetivo** | Localizar productos por texto, categoría o estado. |
| **Precondición** | Sesión activa. |
| **Postcondición** | Se muestra la página de resultados con el total y la paginación. |
| **Ruta** | `GET /productos` |

### Parámetros

| Parámetro | Tipo | Descripción |
|---|---|---|
| `q` | Texto | Busca en código, nombre y descripción. |
| `categoria` | Texto | Categoría válida o vacío para todas. |
| `estado` | Texto | `activos`, `inactivos` o vacío para todos. |
| `pagina` | Entero | Página solicitada, mínimo 1. |

### Flujo principal

1. El administrador abre `/productos`.
2. El sistema consulta el total de productos y calcula las páginas.
3. El sistema muestra 8 productos por página, ordenados por nombre.
4. El administrador escribe un término y presiona “Filtrar”.
5. El formulario envía **GET** con `q`, `categoria`, `estado` y `pagina`.
6. El sistema aplica los filtros y muestra “Mostrando X–Y de Z productos”.
7. El administrador puede limpiar los filtros o cambiar de página.

### Flujos alternativos

- **A1. Sin resultados:** se muestra “Sin productos para mostrar” y una opción
  para limpiar filtros.
- **A2. Categoría inválida:** se ignora el filtro de categoría.
- **A3. Página fuera de rango:** se ajusta a la última página disponible.

### Evidencia

`docs/evidencias/03-listado-productos.png`

---

## 6. CU-04 — Registrar un producto

| Campo | Descripción |
|---|---|
| **Código** | CU-04 |
| **Actor** | Administrador |
| **Objetivo** | Agregar un producto nuevo al catálogo. |
| **Precondición** | Sesión activa. |
| **Postcondición** | El producto queda guardado y visible en el catálogo. |
| **Ruta** | `GET /productos/nuevo` → `POST /productos/guardar` |

### Flujo principal

1. El administrador hace clic en “Nuevo producto”.
2. El sistema muestra el formulario vacío con las categorías disponibles.
3. El administrador diligencia código, nombre, descripción, categoría, precio,
   stock, stock mínimo y estado.
4. El administrador envía el formulario por **POST**.
5. El sistema valida el token CSRF.
6. El sistema valida formato y reglas de negocio.
7. El sistema guarda el producto con `INSERT`.
8. El sistema muestra el mensaje “Producto creado correctamente” y redirige al
   catálogo (PRG).

### Flujos alternativos

- **A1. Código duplicado:** “Ya existe un producto registrado con este código”.
- **A2. Código con formato inválido:** se indica el patrón permitido.
- **A3. Precio vacío o no numérico:** se conserva el formulario y se marca el
  campo.
- **A4. Stock negativo:** se rechaza con mensaje específico.
- **A5. Categoría inválida:** se rechaza aunque se manipule el HTML.
- **A6. Token CSRF inválido:** responde 403.

### Validaciones

| Campo | Regla |
|---|---|
| Código | Obligatorio, 3–20 caracteres, `A-Z`, `0-9` y guiones, único. |
| Nombre | Obligatorio, 3–80 caracteres. |
| Descripción | Máximo 250 caracteres. |
| Categoría | Debe pertenecer al catálogo. |
| Precio | Obligatorio, ≥ 0 y ≤ 9.999.999,99. |
| Stock | Entero, 0–1.000.000. |
| Stock mínimo | Entero, 0–1.000.000. |

### Evidencias

`docs/evidencias/04-formulario-producto.png`  
`docs/evidencias/06-validacion-servidor.png`

---

## 7. CU-05 — Editar un producto

| Campo | Descripción |
|---|---|
| **Código** | CU-05 |
| **Actor** | Administrador |
| **Objetivo** | Actualizar los datos de un producto existente. |
| **Precondición** | Sesión activa y producto existente. |
| **Postcondición** | Los cambios quedan guardados. |
| **Ruta** | `GET /productos/editar?id=` → `POST /productos/guardar` |

### Flujo principal

1. El administrador hace clic en “Editar” en el catálogo o en el detalle.
2. El sistema busca el producto por id y carga el formulario con sus datos.
3. El administrador modifica los campos.
4. El administrador envía el formulario por **POST** con el id oculto.
5. El sistema valida CSRF y reglas de negocio.
6. El sistema ejecuta `UPDATE`.
7. El sistema muestra “Producto actualizado correctamente” y redirige.

### Flujos alternativos

- **A1. Producto inexistente:** responde 404.
- **A2. Código duplicado en otro producto:** se rechaza, pero se permite
  conservar el mismo código del producto editado.
- **A3. Id manipulado:** responde 400 o 404 según el caso.

---

## 8. CU-06 — Consultar el detalle de un producto

| Campo | Descripción |
|---|---|
| **Código** | CU-06 |
| **Actor** | Administrador |
| **Objetivo** | Ver toda la información de un producto. |
| **Precondición** | Sesión activa y producto existente. |
| **Postcondición** | Se muestra la ficha con datos, estado y alerta de stock. |
| **Ruta** | `GET /productos/detalle?id=` |

### Flujo principal

1. El administrador hace clic en “Ver”.
2. El sistema busca el producto por id.
3. El sistema muestra código, nombre, descripción, categoría, precio, stock,
   stock mínimo, estado y fecha de registro.
4. El sistema muestra acciones para editar, eliminar o volver al catálogo.
5. Si el stock es bajo, se muestra una alerta visual.

### Flujos alternativos

- **A1. Id inexistente o inválido:** se muestra la página 404.
- **A2. Producto inactivo:** se indica claramente en la ficha.

### Evidencia

`docs/evidencias/05-detalle-producto.png`

---

## 9. CU-07 — Eliminar un producto

| Campo | Descripción |
|---|---|
| **Código** | CU-07 |
| **Actor** | Administrador |
| **Objetivo** | Retirar un producto del catálogo. |
| **Precondición** | Sesión activa y producto existente. |
| **Postcondición** | El producto se elimina de la base de datos. |
| **Ruta** | `POST /productos/eliminar` |

### Flujo principal

1. El administrador hace clic en “Eliminar”.
2. El sistema muestra una confirmación en JavaScript.
3. Si el administrador confirma, el formulario envía **POST** con `id` y
   `csrfToken`.
4. El sistema valida el token y la existencia del producto.
5. El sistema ejecuta `DELETE`.
6. El sistema muestra “Producto eliminado correctamente” y redirige al catálogo.

### Flujos alternativos

- **A1. Cancelación:** no se envía la petición.
- **A2. Token inválido:** responde 403.
- **A3. Producto ya eliminado:** responde 404.
- **A4. Método GET:** la ruta no implementa `doGet`; responde 405.

---

## 10. CU-08 — Cerrar sesión

| Campo | Descripción |
|---|---|
| **Código** | CU-08 |
| **Actor** | Administrador |
| **Objetivo** | Finalizar la sesión de forma segura. |
| **Precondición** | Sesión activa. |
| **Postcondición** | La sesión se invalida y se redirige al login. |
| **Ruta** | `POST /logout` |

### Flujo principal

1. El administrador hace clic en “Salir”.
2. El formulario envía **POST** con el token CSRF.
3. El sistema valida el token.
4. El sistema invalida la sesión.
5. El sistema redirige a `/login?salir=1`.
6. Cualquier intento de abrir una ruta privada vuelve a redirigir al login.

### Flujos alternativos

- **A1. Token inválido:** responde 403.
- **A2. Acceso por GET:** responde 405 (Method Not Allowed); el cierre de sesión
  solo se realiza por POST para evitar cierres accidentales por enlaces.

---

## 11. Matriz de trazabilidad

| Caso de uso | Requerimiento | Servlet | Vista | Prueba |
|---|---|---|---|---|
| CU-01 | Autenticación | `LoginServlet` | `login.jsp` | `WebAppIT` pasos 1–3 |
| CU-02 | Panel | `InicioServlet` | `inicio.jsp` | `WebAppIT` paso 3 |
| CU-03 | Consulta GET | `ProductoListServlet` | `lista.jsp` | `WebAppIT` paso 4 |
| CU-04 | Registro POST | `ProductoSaveServlet` | `formulario.jsp` | `WebAppIT` pasos 5–7 |
| CU-05 | Edición POST | `ProductoSaveServlet` | `formulario.jsp` | `WebAppIT` paso 8 |
| CU-06 | Detalle GET | `ProductoDetailServlet` | `detalle.jsp` | `WebAppIT` paso 8 |
| CU-07 | Eliminación POST | `ProductoDeleteServlet` | `detalle.jsp` | `WebAppIT` pasos 9–10 |
| CU-08 | Cierre de sesión | `LogoutServlet` | — | `WebAppIT` paso 11 |
