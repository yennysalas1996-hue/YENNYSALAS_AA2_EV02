# Plan de pruebas — Gestión de Inventario Ferretería El Tornillo

**Evidencia:** GA7-220501096-AA2-EV02  
**Proyecto:** Ferretería El Tornillo — Gestión de Inventario  
**Versión del plan:** 1.0  
**Fecha:** 2 de diciembre de 2026

---

## 1. Objetivo

Verificar que el módulo de gestión de inventario cumple con los requisitos
funcionales, las reglas de negocio, la seguridad básica y el flujo web completo,
tanto en pruebas automatizadas como manuales.

---

## 2. Alcance

| Tipo de prueba | Incluido |
|---|---|
| Unitarias de servicios y seguridad | Sí |
| Integración HTTP con Tomcat embebido | Sí |
| Pruebas manuales de interfaz | Sí |
| Pruebas de responsive | Sí |
| Pruebas de carga y estrés | No |
| Pruebas de penetración formales | No |
| Pruebas de accesibilidad con lector de pantalla | Parcial (HTML semántico y ARIA) |

---

## 3. Estrategia

Se aplicó la pirámide de pruebas:

```text
          ┌─────────────────────┐
          │  Integración HTTP   │  1 prueba (flujo completo)
          ├─────────────────────┤
          │  Unitarias          │  14 pruebas (servicios y hash)
          └─────────────────────┘
```

- **Unitarias:** aíslan reglas de negocio y criptografía con JUnit 5 y H2 en
  memoria.
- **Integración:** despliega el WAR real en Tomcat embebido y usa
  `java.net.http.HttpClient` con manejo de cookies para recorrer la aplicación.
- **Manuales:** validan la interfaz, los mensajes, el diseño responsive y las
  capturas de pantalla.

---

## 4. Entorno de pruebas

| Elemento | Versión / valor |
|---|---|
| Sistema operativo | Windows 11 |
| JDK | OpenJDK 17 |
| Maven | 3.9.14 (wrapper) |
| Tomcat (integración) | 10.1.34 embebido |
| Tomcat (manual) | 10.1.34 |
| H2 | 2.3.232 en memoria para pruebas |
| Navegador | Google Chrome (modo headless para capturas) |
| Resolución escritorio | 1440 × 1000 |
| Resolución móvil | 390 × 844 |

### Comando de ejecución

```bat
mvnw.cmd clean verify
```

### Artefactos de resultados

```text
target/surefire-reports/    Pruebas unitarias
target/failsafe-reports/    Prueba de integración
target/gestion-inventario.war
```

---

## 5. Datos de prueba

| Dato | Valor |
|---|---|
| Usuario administrador | `admin@ferreteria.co` |
| Contraseña | `Admin123*` |
| Productos iniciales | 14 |
| Producto usado en integración | `HER-999` / “Producto de prueba IT” |
| Categoría usada | Herramientas |
| Token CSRF inválido | `token-invalido` |

---

## 6. Pruebas unitarias

### 6.1 PasswordHasherTest — 3 casos

| ID | Caso | Entrada | Resultado esperado | Resultado |
|---|---|---|---|---|
| PH-01 | Genera hash con sal y valida contraseña correcta | `Admin123*` | `verificar` devuelve `true` | ✅ |
| PH-02 | Usa sal distinta para cada hash | Dos llamadas a `generar` | Sales e hashes diferentes | ✅ |
| PH-03 | Rechaza datos incompletos | Clave/hash/sal nulos o vacíos | `false` sin excepción | ✅ |

### 6.2 ProductoServiceTest — 7 casos

| ID | Caso | Entrada | Resultado esperado | Resultado |
|---|---|---|---|---|
| PS-01 | Crea producto, normaliza código y calcula totales | Código `her-100` | Código `HER-100`, resumen actualizado | ✅ |
| PS-02 | Rechaza código duplicado sin importar mayúsculas | `her-100` existente | `ValidationException` en `codigo` | ✅ |
| PS-03 | Permite conservar el mismo código al editar | Mismo id y código | Actualización exitosa | ✅ |
| PS-04 | Valida campos obligatorios y reglas de negocio | Datos vacíos e inválidos | Errores en todos los campos | ✅ |
| PS-05 | Busca, filtra y pagina resultados | Texto, categoría, estado y página | Total y elementos correctos | ✅ |
| PS-06 | Actualiza y elimina producto | Id existente | Cambios persistidos y eliminación | ✅ |
| PS-07 | Lista stock bajo y recientes | Productos activos con stock ≤ mínimo | Listas y KPI coinciden; el valor incluye todos los registros | ✅ |

### 6.3 UsuarioServiceTest — 4 casos

| ID | Caso | Entrada | Resultado esperado | Resultado |
|---|---|---|---|---|
| US-01 | Autentica con correo y clave correctos | `admin@ferreteria.co` / `Admin123*` | `Optional` con usuario | ✅ |
| US-02 | Rechaza clave incorrecta | Clave errónea | `Optional.empty()` | ✅ |
| US-03 | Rechaza usuario inactivo | Usuario con `activo = false` | `Optional.empty()` | ✅ |
| US-04 | Rechaza datos vacíos | `null` o cadena vacía | `Optional.empty()` | ✅ |

---

## 7. Prueba de integración HTTP

**Clase:** `co.sena.adso.inventario.WebAppIT`  
**Método:** `flujoCompletoDeGestionDeProductos`  
**Tipo:** integración de extremo a extremo  
**Duración aproximada:** 11 segundos

### Preparación

1. Localiza `target/gestion-inventario.war`.
2. Descomprime el WAR en un directorio temporal.
3. Inicia Tomcat embebido en un puerto aleatorio.
4. Configura H2 en memoria (`jdbc:h2:mem:web_it`).
5. Crea un `HttpClient` con `CookieManager` y sin redirecciones automáticas.

### Pasos y aserciones

| Paso | Acción | Resultado esperado | Resultado |
|---|---|---|---|
| 1 | `GET /productos` sin sesión | 302 a `/login` | ✅ |
| 2 | `GET /login` | 200, formulario y token CSRF | ✅ |
| 3 | `POST /login` con clave incorrecta | 401 y mensaje de error | ✅ |
| 4 | `POST /login` con credenciales correctas | 302 a `/inicio` | ✅ |
| 5 | `GET /inicio` | 200, saludo y “Productos activos” | ✅ |
| 6 | `GET /productos` | 200, 14 productos, “Página 1 de 2” | ✅ |
| 7 | `GET /productos?q=taladro&categoria=Herramientas&estado=activos&pagina=1` | 200, “Taladro percutor 650 W” | ✅ |
| 8 | `GET /productos/nuevo` | 200, formulario y token | ✅ |
| 9 | `POST /productos/guardar` con datos inválidos | 422 y mensaje de validación | ✅ |
| 10 | `POST /productos/guardar` con `HER-999` | 302 a `/productos` | ✅ |
| 11 | `GET /productos?q=HER-999` | 200, producto visible | ✅ |
| 12 | `GET /productos/editar?id=` | 200, datos precargados | ✅ |
| 13 | `POST /productos/guardar` con cambios | 302 | ✅ |
| 14 | `GET /productos/detalle?id=` | 200, “Producto editado IT” y stock 7 | ✅ |
| 15 | `POST /productos/eliminar` con CSRF | 302 | ✅ |
| 16 | `GET /productos?q=HER-999` | 200, “Sin productos para mostrar” | ✅ |
| 17 | `POST /productos/eliminar` con token inválido | 403 | ✅ |
| 18 | `POST /logout` con CSRF | 302 a `/login?salir=1` | ✅ |
| 19 | `GET /productos` después de salir | 302 al login | ✅ |

---

## 8. Pruebas manuales de interfaz

| ID | Caso | Pasos | Resultado esperado | Resultado |
|---|---|---|---|---|
| MI-01 | Ingreso con credenciales válidas | Abrir login, diligenciar y enviar | Panel visible con nombre del usuario | ✅ |
| MI-02 | Mensaje de error de login | Enviar clave incorrecta | Alerta “Correo o contraseña incorrectos” | ✅ |
| MI-03 | Búsqueda por texto | Escribir “taladro” y filtrar | Solo productos coincidentes | ✅ |
| MI-04 | Filtro por categoría y estado | Seleccionar Herramientas / Activos | Lista filtrada y etiqueta “Filtros aplicados” | ✅ |
| MI-05 | Paginación | Clic en “Siguiente” | Página 2 con 6 productos | ✅ |
| MI-06 | Crear producto | Diligenciar formulario válido | Mensaje de éxito y producto en la lista | ✅ |
| MI-07 | Validación de campos | Enviar formulario incompleto | Mensajes por campo, estado 422 | ✅ |
| MI-08 | Editar producto | Cambiar precio y stock | Mensaje de actualización | ✅ |
| MI-09 | Ver detalle | Clic en “Ver” | Ficha completa con alerta si aplica | ✅ |
| MI-10 | Eliminar producto | Confirmar eliminación | Mensaje de éxito y producto ausente | ✅ |
| MI-11 | Cerrar sesión | Clic en “Salir” | Redirección al login | ✅ |
| MI-12 | Ruta privada sin sesión | Abrir `/productos` en otra pestaña | Redirección al login | ✅ |

---

## 9. Pruebas de responsive

| ID | Dispositivo | Resolución | Verificación | Resultado |
|---|---|---|---|---|
| RS-01 | Escritorio | 1440 × 1000 | Panel, tablas y formularios sin desbordes | ✅ |
| RS-02 | Móvil | 390 × 844 | Menú, tarjetas y tabla adaptados | ✅ |
| RS-03 | Móvil | 390 × 844 | Formulario apilado y botones accesibles | ✅ |

Evidencias: `07-vista-movil.png` y `08-formulario-movil.png`.

---

## 10. Pruebas de seguridad

| ID | Caso | Acción | Resultado esperado | Resultado |
|---|---|---|---|---|
| SE-01 | CSRF en guardar | POST sin token | 403 | ✅ |
| SE-02 | CSRF en eliminar | POST con token inválido | 403 | ✅ |
| SE-03 | CSRF en logout | POST sin token | 403 | ✅ |
| SE-04 | Acceso sin sesión | GET a rutas privadas | 302 al login | ✅ |
| SE-05 | Inyección SQL | Buscar `' OR '1'='1` | Tratado como texto, sin error | ✅ |
| SE-06 | XSS reflejado | Buscar `<script>alert(1)</script>` | Texto escapado, sin ejecución | ✅ |
| SE-07 | Contraseña en texto plano | Revisar tabla `usuarios` | Solo hash y sal | ✅ |
| SE-08 | Cabeceras de seguridad | Inspeccionar respuesta | CSP, `nosniff`, `DENY` | ✅ |

---

## 11. Resultados globales

```text
Pruebas unitarias:      14 ejecutadas, 14 exitosas, 0 fallidas
Pruebas de integración:  1 ejecutada,   1 exitosa,  0 fallida
Pruebas manuales:       12 ejecutadas, 12 exitosas
Pruebas responsive:      3 ejecutadas,  3 exitosas
Pruebas de seguridad:    8 ejecutadas,  8 exitosas
------------------------------------------------------------
Total automatizado:     15 pruebas, 100 % exitosas
Build:                  BUILD SUCCESS
```

### Salida de referencia

```text
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 -- PasswordHasherTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0 -- ProductoServiceTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- UsuarioServiceTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0 -- WebAppIT
[INFO] BUILD SUCCESS
```

---

## 12. Defectos encontrados y corregidos

| ID | Defecto | Causa | Corrección | Estado |
|---|---|---|---|---|
| D-01 | Error al registrar el driver H2 en Tomcat | `DriverManager` no detectaba el driver por el classloader | `Class.forName("org.h2.Driver")` en `Database` | Cerrado |
| D-02 | Errores de formato no se mostraban junto a los de negocio | El servlet solo mostraba una fuente de errores | Se combinaron con `validar(...)` y `putIfAbsent` | Cerrado |
| D-03 | Acentos incorrectos en fragmentos JSP | Codificación de los `.jspf` | Entidades HTML y `jsp-property-group` UTF-8 | Cerrado |
| D-04 | Capturas sin ventana visible | Herramienta de captura del navegador integrado | Captura vía Chrome headless con CDP | Cerrado (entorno) |

---

## 13. Criterios de aceptación

- [x] Todos los formularios GET y POST responden correctamente.
- [x] El CRUD funciona de extremo a extremo.
- [x] Las validaciones impiden datos inválidos.
- [x] Las rutas privadas exigen sesión.
- [x] Los POST exigen token CSRF.
- [x] Las contraseñas se almacenan con hash.
- [x] La interfaz es usable en escritorio y móvil.
- [x] Las 15 pruebas automatizadas pasan.
- [x] El proyecto compila y genera el WAR.
- [x] La documentación y las evidencias están completas.

---

## 14. Evidencias de ejecución

| Evidencia | Archivo |
|---|---|
| Login | `docs/evidencias/01-login.png` |
| Panel | `docs/evidencias/02-panel.png` |
| Catálogo | `docs/evidencias/03-listado-productos.png` |
| Formulario | `docs/evidencias/04-formulario-producto.png` |
| Detalle | `docs/evidencias/05-detalle-producto.png` |
| Validación | `docs/evidencias/06-validacion-servidor.png` |
| Móvil catálogo | `docs/evidencias/07-vista-movil.png` |
| Móvil formulario | `docs/evidencias/08-formulario-movil.png` |

---

## 15. Conclusión

El módulo supera satisfactoriamente el plan de pruebas. No quedan defectos
abiertos y se alcanzó una cobertura funcional completa del alcance definido.
