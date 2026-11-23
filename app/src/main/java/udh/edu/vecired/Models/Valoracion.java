package udh.edu.vecired.Models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "valoraciones")
public class Valoracion {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int solicitudId;
    private int usuarioValoradorId;
    private int usuarioValoradoId;

    private int calificacion;
    private String comentario;
    private String fechaValoracion;

    public Valoracion() {

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSolicitudId() {
        return solicitudId;
    }

    public void setSolicitudId(int solicitudId) {
        this.solicitudId = solicitudId;
    }

    public int getUsuarioValoradorId() {
        return usuarioValoradorId;
    }

    public void setUsuarioValoradorId(int usuarioValoradorId) {
        this.usuarioValoradorId = usuarioValoradorId;
    }

    public int getUsuarioValoradoId() {
        return usuarioValoradoId;
    }

    public void setUsuarioValoradoId(int usuarioValoradoId) {
        this.usuarioValoradoId = usuarioValoradoId;
    }

    public int getCalificacion() {
        return calificacion;
    }

    public void setCalificacion(int calificacion) {
        this.calificacion = calificacion;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public String getFechaValoracion() {
        return fechaValoracion;
    }

    public void setFechaValoracion(String fechaValoracion) {
        this.fechaValoracion = fechaValoracion;
    }
}
