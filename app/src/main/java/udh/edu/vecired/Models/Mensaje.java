package udh.edu.vecired.Models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "mensajes")
public class Mensaje {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int emisorId;
    private int receptorId;
    private String contenido;
    private String fecha;
    private boolean leido;

    public Mensaje() {
    }

    public Mensaje(int emisorId, int receptorId, String contenido, String fecha,
                   boolean leido) {
        this.emisorId = emisorId;
        this.receptorId = receptorId;
        this.contenido = contenido;
        this.fecha = fecha;
        this.leido = leido;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEmisorId() {
        return emisorId;
    }

    public void setEmisorId(int emisorId) {
        this.emisorId = emisorId;
    }

    public int getReceptorId() {
        return receptorId;
    }

    public void setReceptorId(int receptorId) {
        this.receptorId = receptorId;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public boolean isLeido() {
        return leido;
    }

    public void setLeido(boolean leido) {
        this.leido = leido;
    }
}
