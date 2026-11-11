package udh.edu.vecired.Models;

public class Usuario {

    private int id;
    private String nombre;
    private String correo;
    private String contrasena;
    private String barrio;

    public Usuario() {
    }

    public Usuario(int id, String nombre, String correo, String contraseña, String barrio) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.contrasena = contraseña;
        this.barrio = barrio;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public String getBarrio() {
        return barrio;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public void setBarrio(String barrio) {
        this.barrio = barrio;
    }
}


