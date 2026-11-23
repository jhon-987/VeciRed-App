
package udh.edu.vecired.Controller;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import udh.edu.vecired.Database.AppDatabase;
import udh.edu.vecired.Database.SolicitudDao;
import udh.edu.vecired.Models.Solicitud;

public class SolicitudController {

    private final SolicitudDao solicitudDao;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    public SolicitudController(Context context) {
        AppDatabase db = AppDatabase.getDatabase(context);
        solicitudDao = db.solicitudDao();
    }

    public void registrarSolicitud(
            Solicitud solicitud,
            ResultadoCallback<Boolean> callback) {

        executor.execute(() -> {

            boolean resultado = false;

            if (solicitud != null) {

                Solicitud existente =
                        solicitudDao.buscarSolicitudPendiente(
                                solicitud.getPublicacionId(),
                                solicitud.getSolicitanteId());

                if (existente == null) {
                    solicitudDao.insertar(solicitud);
                    resultado = true;
                }
            }

            boolean finalResultado = resultado;

            mainHandler.post(() ->
                    callback.onResultado(finalResultado));
        });
    }

    public void obtenerEnviadas(
            int usuarioId,
            ResultadoCallback<List<Solicitud>> callback) {

        executor.execute(() -> {

            List<Solicitud> solicitudes =
                    solicitudDao.obtenerEnviadas(usuarioId);

            mainHandler.post(() ->
                    callback.onResultado(solicitudes));
        });
    }

    public void obtenerRecibidas(
            int usuarioId,
            ResultadoCallback<List<Solicitud>> callback) {

        executor.execute(() -> {

            List<Solicitud> solicitudes =
                    solicitudDao.obtenerRecibidas(usuarioId);

            mainHandler.post(() ->
                    callback.onResultado(solicitudes));
        });
    }

    public void aceptarSolicitud(
            int solicitudId,
            ResultadoCallback<Boolean> callback) {

        executor.execute(() -> {

            solicitudDao.aceptarSolicitud(solicitudId);

            mainHandler.post(() ->
                    callback.onResultado(true));
        });
    }

    public void rechazarSolicitud(
            int solicitudId,
            ResultadoCallback<Boolean> callback) {

        executor.execute(() -> {

            solicitudDao.rechazarSolicitud(solicitudId);

            mainHandler.post(() ->
                    callback.onResultado(true));
        });
    }

    public void completarSolicitud(
            int solicitudId,
            ResultadoCallback<Boolean> callback) {

        executor.execute(() -> {

            boolean resultado = false;

            List<Solicitud> solicitudes =
                    solicitudDao.obtenerPorId(solicitudId);

            if (solicitudes != null && !solicitudes.isEmpty()) {

                Solicitud solicitud = solicitudes.get(0);

                if ("ACEPTADA".equals(solicitud.getEstado())) {

                    solicitud.setEstado("COMPLETADA");
                    solicitudDao.actualizar(solicitud);

                    resultado = true;
                }
            }

            boolean finalResultado = resultado;

            mainHandler.post(() ->
                    callback.onResultado(finalResultado));
        });
    }

    public interface ResultadoCallback<T> {
        void onResultado(T resultado);
    }
}
