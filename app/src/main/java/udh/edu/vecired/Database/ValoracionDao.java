package udh.edu.vecired.Database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import udh.edu.vecired.Models.Valoracion;

@Dao
public interface ValoracionDao {

    @Insert
    void insertar(Valoracion valoracion);

    @Update
    void actualizar(Valoracion valoracion);

    @Delete
    void eliminar(Valoracion valoracion);

    @Query("SELECT * FROM valoraciones ORDER BY id DESC")
    List<Valoracion> obtenerTodas();

    @Query("SELECT * FROM valoraciones WHERE usuarioValoradoId = :usuarioId ORDER BY id DESC")
    List<Valoracion> obtenerPorUsuarioValorado(int usuarioId);

    @Query("SELECT * FROM valoraciones WHERE solicitudId = :solicitudId")
    Valoracion obtenerPorSolicitud(int solicitudId);

    @Query("SELECT AVG(calificacion) FROM valoraciones WHERE usuarioValoradoId = :usuarioId")
    Double obtenerPromedioCalificacion(int usuarioId);

    @Query("SELECT COUNT(*) FROM valoraciones WHERE usuarioValoradoId = :usuarioId")
    int contarValoraciones(int usuarioId);
    @Query("SELECT * FROM valoraciones WHERE solicitudId = :solicitudId " +
            "AND usuarioValoradorId = :usuarioValoradorId LIMIT 1")
    Valoracion obtenerPorSolicitudYValorador( int solicitudId, int usuarioValoradorId);
}
