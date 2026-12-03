package co.sena.adso.inventario.model;

import java.io.Serial;
import java.io.Serializable;

/**
 * Usuario autenticado que se guarda en la sesion HTTP.
 * No contiene la contrasena ni el hash: esos datos solo viven en la capa DAO.
 */
public class Usuario implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String nombre;
    private String correo;
    private String rol;

    public Usuario() {
    }

    public Usuario(Long id, String nombre, String correo, String rol) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    /**
     * Iniciales del usuario para el avatar de la barra superior.
     */
    public String getIniciales() {
        if (nombre == null || nombre.isBlank()) {
            return "US";
        }
        String[] partes = nombre.trim().split("\\s+");
        if (partes.length == 1) {
            return partes[0].substring(0, Math.min(2, partes[0].length())).toUpperCase();
        }
        return (partes[0].charAt(0) + "" + partes[1].charAt(0)).toUpperCase();
    }
}
