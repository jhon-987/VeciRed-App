package udh.edu.vecired.Controller;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import udh.edu.vecired.Database.AppDatabase;
import udh.edu.vecired.Database.SolicitudDao;
import udh.edu.vecired.Models.Publicacion;
import udh.edu.vecired.Models.Solicitud;

public class SolicitudController {

    private final SolicitudDao solicitudDao;
    private final AppDatabase db;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public SolicitudController(Context context) {
        db = AppDatabase.getDatabase(context);
        solicitudDao = db.solicitudDao();
    }

    public void registrarSolicitud(Solicitud solicitud, ResultadoCallback<Boolean> callback) {

        executor.execute(() -> {
            boolean[] resultado = {false};
            try {
                db.runInTransaction(() -> {
                    if (solicitud == null
                            || solicitud.getPublicacionId() <= 0
                            || solicitud.getSolicitanteId() <= 0
                            || solicitud.getPropietarioId() <= 0
                            || solicitud.getSolicitanteId() == solicitud.getPropietarioId()
                            || !"PENDIENTE".equals(solicitud.getEstado())
                            || (!"PRESTAMO".equals(solicitud.getTipoSolicitud())
                            && !"INTERCAMBIO".equals(solicitud.getTipoSolicitud()))) {
                        return;
                    }

                    Publicacion publicacion = db.publicacionDao().buscarPorId(solicitud.getPublicacionId());

                    if (publicacion == null
                            || publicacion.getPropietarioId() != solicitud.getPropietarioId()
                            || !"Disponible".equals(publicacion.getEstado())) {
                        return;
                    }

                    Solicitud existente = solicitudDao.buscarSolicitudPendiente(
                            solicitud.getPublicacionId(),
                            solicitud.getSolicitanteId());

                    if (existente != null) {
                        return;
                    }

                    solicitudDao.insertar(solicitud);
                    resultado[0] = true;
                });

            } catch (Exception e) {
                resultado[0] = false;
            }
            mainHandler.post(() -> callback.onResultado(resultado[0]));
        });
    }

    public void obtenerEnviadas(int usuarioId, ResultadoCallback<List<Solicitud>> callback) {

        executor.execute(() -> {
            List<Solicitud> solicitudes = solicitudDao.obtenerEnviadas(usuarioId);

            mainHandler.post(() -> callback.onResultado(solicitudes));
        });
    }

    public void obtenerRecibidas(int usuarioId, ResultadoCallback<List<Solicitud>> callback) {

        executor.execute(() -> {
            List<Solicitud> solicitudes = solicitudDao.obtenerRecibidas(usuarioId);

            mainHandler.post(() -> callback.onResultado(solicitudes));
        });
    }

    public void aceptarSolicitud(int solicitudId, int usuarioId,
            ResultadoCallback<Boolean> callback) {

        executor.execute(() -> {
            boolean[] resultado = {false};

            try {
                db.runInTransaction(() -> {
                    Solicitud solicitud = solicitudDao.obtenerSolicitudPorId(solicitudId);

                    if (solicitud == null
                            || solicitud.getPropietarioId() != usuarioId
                            || !"PENDIENTE".equals(solicitud.getEstado())) {
                        return;
                    }

                    Publicacion publicacion = db.publicacionDao().buscarPorId(
                            solicitud.getPublicacionId());

                    if (publicacion == null
                            || publicacion.getPropietarioId() != usuarioId
                            || !"Disponible".equals(publicacion.getEstado())) {
                        return;
                    }

                    int actualizadas =
                            solicitudDao.aceptarSolicitudValidada(solicitudId, usuarioId);

                    if (actualizadas == 1) {
                        solicitudDao.rechazarOtrasPendientes(solicitud.getPublicacionId(), solicitudId);

                        publicacion.setEstado("Reservada");
                        db.publicacionDao().actualizar(publicacion);

                        resultado[0] = true;
                    }
                });

            } catch (Exception e) {
                resultado[0] = false;
            }

            mainHandler.post(() -> callback.onResultado(resultado[0]));
        });
    }

    public void rechazarSolicitud(int solicitudId, int usuarioId,
            ResultadoCallback<Boolean> callback) {

        executor.execute(() -> {
            boolean resultado = false;

            try {
                resultado = solicitudDao.rechazarSolicitudValidada(solicitudId, usuarioId) == 1;

            } catch (Exception e) {
                resultado = false;
            }

            boolean finalResultado = resultado;

            mainHandler.post(() -> callback.onResultado(finalResultado));
        });
    }

    public void completarSolicitud(int solicitudId, int usuarioId,
            ResultadoCallback<Boolean> callback) {

        executor.execute(() -> {
            boolean[] resultado = {false};

            try {
                db.runInTransaction(() -> {
                    Solicitud solicitud = solicitudDao.obtenerSolicitudPorId(solicitudId);

                    if (solicitud == null
                            || solicitud.getPropietarioId() != usuarioId
                            || !"ACEPTADA".equals(solicitud.getEstado())) {
                        return;
                    }

                    Publicacion publicacion = db.publicacionDao().buscarPorId(solicitud.getPublicacionId());

                    if (publicacion == null
                            || publicacion.getPropietarioId() != usuarioId
                            || !"Reservada".equals(publicacion.getEstado())) {
                        return;
                    }

                    if ("PRESTAMO".equals(solicitud.getTipoSolicitud())) {
                        publicacion.setEstado("Disponible");
                    } else if ("INTERCAMBIO".equals(solicitud.getTipoSolicitud())) {
                        publicacion.setEstado("No disponible");
                    } else {
                        return;
                    }

                    solicitud.setEstado("COMPLETADA");

                    solicitudDao.actualizar(solicitud);
                    db.publicacionDao().actualizar(publicacion);

                    resultado[0] = true;
                });
            } catch (Exception e) {
                resultado[0] = false;
            }

            mainHandler.post(() -> callback.onResultado(resultado[0]));
        });
    }

    public interface ResultadoCallback<T> {
        void onResultado(T resultado);
    }
}
