package co.sena.adso.inventario;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.io.IOException;
import java.io.InputStream;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba de integración completa: despliega el WAR en Tomcat embebido y recorre
 * el flujo real de la aplicación por HTTP (login, listado, creación, edición,
 * validación, eliminación, CSRF y cierre de sesión).
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class WebAppIT {

    private static final Pattern TOKEN_CSRF =
            Pattern.compile("name=\"csrfToken\" value=\"([^\"]+)\"");
    private static final Pattern ID_PRODUCTO =
            Pattern.compile("/productos/detalle\\?id=(\\d+)");

    private Tomcat tomcat;
    private Path directorioTrabajo;
    private String baseUrl;
    private HttpClient cliente;
    private String token;

    @BeforeAll
    void iniciarServidor() throws Exception {
        String war = System.getProperty("war.file", "target/gestion-inventario.war");
        Path archivoWar = Path.of(war).toAbsolutePath();
        assertTrue(Files.exists(archivoWar), "No existe el WAR: " + archivoWar);

        directorioTrabajo = Files.createTempDirectory("inventario-it-");
        Path aplicacion = directorioTrabajo.resolve("webapp");
        descomprimir(archivoWar, aplicacion);

        Path baseTomcat = directorioTrabajo.resolve("tomcat");
        Path appBase = directorioTrabajo.resolve("webapps");
        Files.createDirectories(baseTomcat);
        Files.createDirectories(appBase);

        System.setProperty("inventario.db.url",
                "jdbc:h2:mem:web_it;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE");

        tomcat = new Tomcat();
        tomcat.setBaseDir(baseTomcat.toAbsolutePath().toString());
        tomcat.setPort(0);
        tomcat.getConnector().setProperty("address", "127.0.0.1");
        tomcat.getHost().setAppBase(appBase.toAbsolutePath().toString());
        Context contexto = tomcat.addWebapp("", aplicacion.toAbsolutePath().toString());
        contexto.setParentClassLoader(WebAppIT.class.getClassLoader());

        tomcat.start();
        baseUrl = "http://127.0.0.1:" + tomcat.getConnector().getLocalPort();

        CookieManager cookies = new CookieManager();
        cookies.setCookiePolicy(CookiePolicy.ACCEPT_ALL);
        cliente = HttpClient.newBuilder()
                .cookieHandler(cookies)
                .followRedirects(HttpClient.Redirect.NEVER)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @AfterAll
    void detenerServidor() throws Exception {
        if (tomcat != null) {
            tomcat.stop();
            tomcat.destroy();
        }
        if (directorioTrabajo != null && Files.exists(directorioTrabajo)) {
            try (var rutas = Files.walk(directorioTrabajo)) {
                rutas.sorted(java.util.Comparator.reverseOrder()).forEach(ruta -> {
                    try {
                        Files.deleteIfExists(ruta);
                    } catch (IOException ignored) {
                        // Limpieza best-effort en Windows.
                    }
                });
            }
        }
    }

    @Test
    void flujoCompletoDeGestionDeProductos() throws Exception {
        // 1. Sin sesión, una ruta privada redirige al login.
        HttpResponse<String> privada = get("/productos");
        assertEquals(302, privada.statusCode());
        assertTrue(ubicacion(privada).contains("/login"));

        // 2. Formulario de ingreso y validación de credenciales incorrectas.
        HttpResponse<String> login = get("/login");
        assertEquals(200, login.statusCode());
        assertTrue(login.body().contains("Iniciar sesión"));
        String tokenLogin = extraerToken(login.body());
        assertNotNull(tokenLogin);

        HttpResponse<String> credencialesMalas = post("/login",
                formulario(Map.of("csrfToken", tokenLogin, "correo", "admin@ferreteria.co",
                        "clave", "clave-incorrecta")));
        assertEquals(401, credencialesMalas.statusCode());
        assertTrue(credencialesMalas.body().contains("Correo o contraseña incorrectos"));

        // 3. Ingreso correcto y panel.
        HttpResponse<String> ingreso = post("/login",
                formulario(Map.of("csrfToken", tokenLogin, "correo", "admin@ferreteria.co",
                        "clave", "Admin123*")));
        assertEquals(302, ingreso.statusCode());
        assertTrue(ubicacion(ingreso).endsWith("/inicio"));

        HttpResponse<String> panel = get("/inicio");
        assertEquals(200, panel.statusCode());
        assertTrue(panel.body().contains("Hola, Administrador Ferreteria"));
        assertTrue(panel.body().contains("Productos activos"));
        token = extraerToken(panel.body());
        assertNotNull(token);

        // 4. Listado con datos iniciales y búsqueda por GET.
        HttpResponse<String> listado = get("/productos");
        assertEquals(200, listado.statusCode());
        assertTrue(listado.body().contains("Brocha de cerda 3 pulgadas"));
        assertTrue(listado.body().contains("Mostrando 1–8 de 14 productos."));
        assertTrue(listado.body().contains("Página 1 de 2"));

        HttpResponse<String> busqueda = get("/productos?q=taladro&categoria=Herramientas&estado=activos&pagina=1");
        assertEquals(200, busqueda.statusCode());
        assertTrue(busqueda.body().contains("Taladro percutor 650 W"));
        assertTrue(busqueda.body().contains("Filtros aplicados"));

        // 5. Formulario de creación.
        HttpResponse<String> formulario = get("/productos/nuevo");
        assertEquals(200, formulario.statusCode());
        assertTrue(formulario.body().contains("Nuevo producto"));
        token = extraerToken(formulario.body());

        // 6. Validación del servidor: formulario incompleto.
        HttpResponse<String> invalido = post("/productos/guardar",
                formulario(Map.of("csrfToken", token, "codigo", "x", "nombre", "x",
                        "categoria", "", "precio", "", "stock", "", "stockMinimo", "")));
        assertEquals(422, invalido.statusCode());
        assertTrue(invalido.body().contains("Revise la información del formulario"));

        // 7. Creación correcta y verificación en el listado.
        HttpResponse<String> creado = post("/productos/guardar",
                formulario(datosProducto(null, "HER-999", "Producto de prueba IT", "12345.67", 5, 2)));
        assertEquals(302, creado.statusCode());
        assertTrue(ubicacion(creado).endsWith("/productos"));

        HttpResponse<String> encontrado = get("/productos?q=HER-999");
        assertEquals(200, encontrado.statusCode());
        assertTrue(encontrado.body().contains("Producto de prueba IT"));
        long id = extraerIdProducto(encontrado.body());

        // 8. Edición y actualización.
        HttpResponse<String> edicion = get("/productos/editar?id=" + id);
        assertEquals(200, edicion.statusCode());
        assertTrue(edicion.body().contains("Editar producto"));
        assertTrue(edicion.body().contains("HER-999"));
        token = extraerToken(edicion.body());

        HttpResponse<String> actualizado = post("/productos/guardar",
                formulario(datosProducto(id, "HER-999", "Producto editado IT", "15000.00", 7, 3)));
        assertEquals(302, actualizado.statusCode());

        HttpResponse<String> detalle = get("/productos/detalle?id=" + id);
        assertEquals(200, detalle.statusCode());
        assertTrue(detalle.body().contains("Producto editado IT"));
        assertTrue(detalle.body().contains("7"));

        // 9. Eliminación con POST y token CSRF.
        token = extraerToken(detalle.body());
        HttpResponse<String> eliminado = post("/productos/eliminar",
                formulario(Map.of("csrfToken", token, "id", String.valueOf(id))));
        assertEquals(302, eliminado.statusCode());

        HttpResponse<String> sinResultados = get("/productos?q=HER-999");
        assertEquals(200, sinResultados.statusCode());
        assertTrue(sinResultados.body().contains("Sin productos para mostrar"));

        // 10. Un POST sin token CSRF válido debe rechazarse.
        HttpResponse<String> sinToken = post("/productos/eliminar",
                formulario(Map.of("csrfToken", "token-invalido", "id", "1")));
        assertEquals(403, sinToken.statusCode());

        // 11. Cierre de sesión y protección de rutas.
        token = extraerToken(get("/inicio").body());
        HttpResponse<String> salida = post("/logout", formulario(Map.of("csrfToken", token)));
        assertEquals(302, salida.statusCode());
        assertTrue(ubicacion(salida).contains("/login?salir=1"));

        HttpResponse<String> despuesDeSalir = get("/productos");
        assertEquals(302, despuesDeSalir.statusCode());
        assertFalse(ubicacion(despuesDeSalir).contains("/productos"));
    }

    private Map<String, String> datosProducto(Long id, String codigo, String nombre,
                                               String precio, int stock, int minimo) {
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("csrfToken", token);
        if (id != null) {
            datos.put("id", String.valueOf(id));
        }
        datos.put("codigo", codigo);
        datos.put("nombre", nombre);
        datos.put("descripcion", "Registro creado por la prueba de integración web.");
        datos.put("categoria", "Herramientas");
        datos.put("precio", precio);
        datos.put("stock", String.valueOf(stock));
        datos.put("stockMinimo", String.valueOf(minimo));
        datos.put("activo", "true");
        return datos;
    }

    private HttpResponse<String> get(String ruta) throws Exception {
        HttpRequest solicitud = HttpRequest.newBuilder(URI.create(baseUrl + ruta))
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "text/html,application/xhtml+xml")
                .GET()
                .build();
        return cliente.send(solicitud, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private HttpResponse<String> post(String ruta, String cuerpo) throws Exception {
        HttpRequest solicitud = HttpRequest.newBuilder(URI.create(baseUrl + ruta))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(cuerpo, StandardCharsets.UTF_8))
                .build();
        return cliente.send(solicitud, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private String formulario(Map<String, String> datos) {
        StringBuilder cuerpo = new StringBuilder();
        datos.forEach((clave, valor) -> {
            if (!cuerpo.isEmpty()) {
                cuerpo.append('&');
            }
            cuerpo.append(URLEncoder.encode(clave, StandardCharsets.UTF_8));
            cuerpo.append('=');
            cuerpo.append(URLEncoder.encode(valor == null ? "" : valor, StandardCharsets.UTF_8));
        });
        return cuerpo.toString();
    }

    private String extraerToken(String html) {
        Matcher matcher = TOKEN_CSRF.matcher(html);
        assertTrue(matcher.find(), "La página no contiene el token CSRF.");
        return matcher.group(1);
    }

    private long extraerIdProducto(String html) {
        Matcher matcher = ID_PRODUCTO.matcher(html);
        assertTrue(matcher.find(), "No se encontró el enlace de detalle del producto.");
        return Long.parseLong(matcher.group(1));
    }

    private String ubicacion(HttpResponse<String> respuesta) {
        return respuesta.headers().firstValue("Location").orElse("");
    }

    private void descomprimir(Path archivoWar, Path destino) throws IOException {
        Files.createDirectories(destino);
        try (InputStream entrada = Files.newInputStream(archivoWar);
             ZipInputStream zip = new ZipInputStream(entrada, StandardCharsets.UTF_8)) {
            ZipEntry entradaZip;
            while ((entradaZip = zip.getNextEntry()) != null) {
                Path salida = destino.resolve(entradaZip.getName()).normalize();
                if (!salida.startsWith(destino)) {
                    throw new IOException("Entrada ZIP insegura: " + entradaZip.getName());
                }
                if (entradaZip.isDirectory()) {
                    Files.createDirectories(salida);
                } else {
                    if (salida.getParent() != null) {
                        Files.createDirectories(salida.getParent());
                    }
                    Files.copy(zip, salida, StandardCopyOption.REPLACE_EXISTING);
                }
                zip.closeEntry();
            }
        }
    }
}
