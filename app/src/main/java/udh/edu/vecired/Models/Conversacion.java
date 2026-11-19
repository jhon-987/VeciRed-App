package udh.edu.vecired.Models;

public class Conversacion {

    private int usuarioId;
    private String nombreUsuario;
    private String ultimoMensaje;
    private String fecha;

    public Conversacion(int usuarioId, String nombreUsuario,
                        String ultimoMensaje, String fecha) {
        this.usuarioId = usuarioId;
        this.nombreUsuario = nombreUsuario;
        this.ultimoMensaje = ultimoMensaje;
        this.fecha = fecha;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getUltimoMensaje() {
        return ultimoMensaje;
    }

    public String getFecha() {
        return fecha;
    }
}
