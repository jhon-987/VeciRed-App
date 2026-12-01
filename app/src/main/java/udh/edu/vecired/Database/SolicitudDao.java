package udh.edu.vecired.Database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import udh.edu.vecired.Models.Solicitud;
@Dao
public interface SolicitudDao {

    @Insert
    void insertar(Solicitud solicitud);

    @Update
    public void actualizar(Solicitud solicitud);

    @Delete
    public void eliminar(Solicitud solicitud);

    @Query("SELECT * FROM solicitudes WHERE solicitanteId = :usuarioId ORDER BY id DESC")
    List<Solicitud> obtenerEnviadas(int usuarioId);

    @Query("SELECT * FROM solicitudes WHERE propietarioId = :usuarioId ORDER BY id DESC")
    List<Solicitud> obtenerRecibidas(int usuarioId);

    @Query("SELECT * FROM solicitudes WHERE publicacionId = :publicacionId " +
            "AND solicitanteId = :solicitanteId " +
            "AND estado = 'PENDIENTE' LIMIT 1")
    Solicitud buscarSolicitudPendiente(int publicacionId, int solicitanteId);

    @Query("SELECT * FROM solicitudes WHERE id = :solicitudId LIMIT 1")
    Solicitud obtenerSolicitudPorId(int solicitudId);

    @Query("UPDATE solicitudes SET estado = 'ACEPTADA' WHERE id = :solicitudId " +
            "AND propietarioId = :usuarioId AND estado = 'PENDIENTE'")
    int aceptarSolicitudValidada(int solicitudId, int usuarioId);

    @Query("UPDATE solicitudes SET estado = 'RECHAZADA' WHERE id = :solicitudId " +
            "AND propietarioId = :usuarioId AND estado = 'PENDIENTE'")
    int rechazarSolicitudValidada(int solicitudId, int usuarioId);

    @Query("UPDATE solicitudes SET estado = 'RECHAZADA' WHERE publicacionId = :publicacionId " +
            "AND id != :solicitudId AND estado = 'PENDIENTE'")
    int rechazarOtrasPendientes(int publicacionId, int solicitudId);
}
