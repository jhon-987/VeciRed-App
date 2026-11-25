package udh.edu.vecired.Controller;

import android.content.Context;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import udh.edu.vecired.Database.AppDatabase;
import udh.edu.vecired.Database.UsuarioDao;
import udh.edu.vecired.Models.Usuario;

public class UsuarioController {

    private final UsuarioDao usuarioDao;
    private static Usuario usuarioActual;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public UsuarioController(Context context){
        AppDatabase db = AppDatabase.getDatabase(context);
        usuarioDao  = db.usuarioDao();
    }

    public void registrarUsuario(Usuario usuario, ResultadoCallback<Boolean> callback){

        executor.execute(() ->{
            Usuario existente =
                    usuarioDao.buscarPorCorreo(usuario.getCorreo());
            boolean resultado = false;

            if (existente == null){
                usuarioDao.insertar(usuario);
                resultado = true;
            }

            boolean finalResultado = resultado;

            android.os.Handler mainHandler =
                    new android.os.Handler(android.os.Looper.getMainLooper());

            mainHandler.post(() -> callback.onResultado(finalResultado));
        });
    }

    public void iniciarSesion (
            String correo,
            String contrasena,
            ResultadoCallback<Boolean> callback){

        executor.execute(() -> {
            Usuario usuario =
                    usuarioDao.iniciarSesion(correo, contrasena);

            boolean resultado = usuario != null;

            if (resultado){
                usuarioActual = usuario;
            }

            android.os.Handler mainHandler =
                    new android.os.Handler(android.os.Looper.getMainLooper());

            mainHandler.post(() -> callback.onResultado(resultado));
        });
    }

    public Usuario obtenerUsuarioActual() {
        return usuarioActual;
    }

    public interface ResultadoCallback<T> {
            void onResultado(T resultado);
        }
    public void cerrarSesion(){
        usuarioActual = null;
    }

    public void actualizarPerfil(
            String nombre,
            String correo,
            String direccion,
            ResultadoCallback<Boolean> callback) {

        executor.execute(() -> {

            boolean resultado = false;

            if (usuarioActual != null
                    && !nombre.trim().isEmpty()
                    && !correo.trim().isEmpty()
                    && !direccion.trim().isEmpty()) {

                Usuario existente = usuarioDao.buscarPorCorreo(correo);

                if (existente == null
                        || existente.getId() == usuarioActual.getId()) {

                    usuarioActual.setNombre(nombre);
                    usuarioActual.setCorreo(correo);
                    usuarioActual.setDireccion(direccion);

                    usuarioDao.actualizar(usuarioActual);
                    resultado = true;
                }
            }

            boolean finalResultado = resultado;

            android.os.Handler mainHandler =
                    new android.os.Handler(android.os.Looper.getMainLooper());

            mainHandler.post(() ->
                    callback.onResultado(finalResultado));
        });
    }
}
