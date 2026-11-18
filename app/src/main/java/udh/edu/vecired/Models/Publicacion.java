package udh.edu.vecired.Models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "publicaciones")
public class Publicacion {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private String estado;
    private String barrio;
    private String propietario;

    public Publicacion(int id, String titulo, String descripcion,
                       String categoria, String estado,
                       String barrio, String propietario) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.estado = estado;
        this.barrio = barrio;
        this.propietario = propietario;
    }

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getEstado() {
        return estado;
    }

    public String getBarrio() {
        return barrio;
    }

    public String getPropietario() {
        return propietario;
    }
}
