package udh.edu.vecired.Controller;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import udh.edu.vecired.Database.AppDatabase;
import udh.edu.vecired.Database.SolicitudDao;
import udh.edu.vecired.Database.ValoracionDao;
import udh.edu.vecired.Models.Solicitud;
import udh.edu.vecired.Models.Valoracion;

public class ValoracionController {

    private final ValoracionDao valoracionDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final SolicitudDao solicitudDao;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public ValoracionController(Context context) {
        AppDatabase db = AppDatabase.getDatabase(context);
        valoracionDao = db.valoracionDao();
        solicitudDao = db.solicitudDao();
    }

    public void registrarValoracion(
            Valoracion valoracion,
            UsuarioController.ResultadoCallback<Boolean> callback) {

        executor.execute(() -> {

            boolean resultado = false;

            if (valoracion != null
                    && valoracion.getSolicitudId() > 0
                    && valoracion.getUsuarioValoradorId() > 0
                    && valoracion.getUsuarioValoradoId() > 0
                    && valoracion.getUsuarioValoradorId()
                    != valoracion.getUsuarioValoradoId()
                    && valoracion.getCalificacion() >= 1
                    && valoracion.getCalificacion() <= 5) {

                List<Solicitud> solicitudes =
                        solicitudDao.obtenerPorId(valoracion.getSolicitudId());

                if (solicitudes != null && !solicitudes.isEmpty()) {

                    Solicitud solicitud = solicitudes.get(0);

                    boolean completada = "COMPLETADA".equals(solicitud.getEstado());

                    boolean participantesValidos =
                            (valoracion.getUsuarioValoradorId() == solicitud.getSolicitanteId()
                                    && valoracion.getUsuarioValoradoId()
                                    == solicitud.getPropietarioId())
                                    || (valoracion.getUsuarioValoradorId()
                                    == solicitud.getPropietarioId()
                                    && valoracion.getUsuarioValoradoId()
                                    == solicitud.getSolicitanteId());

                    Valoracion existente =
                            valoracionDao.obtenerPorSolicitudYValorador(valoracion.getSolicitudId(),
                                    valoracion.getUsuarioValoradorId()
                            );

                    if (completada && participantesValidos && existente == null) {

                        valoracionDao.insertar(valoracion);
                        resultado = true;
                    }
                }
            }
            boolean finalResultado = resultado;

            mainHandler.post(() ->
                    callback.onResultado(finalResultado)
            );
        });
    }

    public void obtenerValoracion(int usuarioId,
                                  UsuarioController.ResultadoCallback<List<Valoracion>> callback) {

        executor.execute(() -> {
            List<Valoracion> lista = valoracionDao.obtenerPorUsuarioValorado(usuarioId);

            mainHandler.post(() -> callback.onResultado(lista));
        });
    }

    public void obtenerPromedio(int usuarioId,
                                UsuarioController.ResultadoCallback<Double> callback) {

        executor.execute(() -> {
            Double promedio =
                    valoracionDao.obtenerPromedioCalificacion(usuarioId);

            mainHandler.post(() -> callback.onResultado(promedio));
        });
    }
    public void contarValoraciones(int usuarioId,
                                   UsuarioController.ResultadoCallback<Integer> callback) {
        executor.execute(() -> {
            int cantidad = valoracionDao.contarValoraciones(usuarioId);

            mainHandler.post(() -> callback.onResultado(cantidad));
        });
    }

    public void cerrar() {
        executor.shutdown();
    }
}
