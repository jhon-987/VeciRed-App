package udh.edu.vecired.Database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

import udh.edu.vecired.Models.Mensaje;

@Dao
public interface MensajeDao {

    @Insert
    void insertar(Mensaje mensaje);

    @Query("SELECT * FROM mensajes WHERE (emisorId = :usuario1 AND receptorId = :usuario2) OR " +
            "(emisorId = :usuario2 AND receptorId = :usuario1) ORDER BY id ASC")
    List<Mensaje> obtenerConversacion(int usuario1, int usuario2);

    @Query("UPDATE mensajes SET leido = 1 " +
            "WHERE emisorId = :emisorId AND receptorId = :receptorId")
    void marcarComoLeidos(int emisorId, int receptorId);

    @Query("SELECT CASE " +
            "WHEN emisorId = :usuarioId THEN receptorId " +
            "ELSE emisorId END " +
            "FROM mensajes " +
            "WHERE emisorId = :usuarioId OR receptorId = :usuarioId " +
            "GROUP BY CASE " +
            "WHEN emisorId = :usuarioId THEN receptorId " +
            "ELSE emisorId END " +
            "ORDER BY MAX(id) DESC")
    List<Integer> obtenerUsuariosConversacion(int usuarioId);

    @Query("SELECT * FROM mensajes WHERE " +
            "(emisorId = :usuario1 AND receptorId = :usuario2) OR " +
            "(emisorId = :usuario2 AND receptorId = :usuario1) " +
            "ORDER BY id DESC LIMIT 1")
    Mensaje obtenerUltimoMensaje(int usuario1, int usuario2);
}
