package udh.edu.vecired.Controller;

import java.util.ArrayList;

import udh.edu.vecired.Models.Usuario;

public class UsuarioController {

    private static ArrayList<Usuario> usuarios = new ArrayList<>();
    private static Usuario usuarioActual;

    public boolean registrarUsuario(Usuario usuario){
        if (usuario == null){
            return false;
        }
        for (Usuario u: usuarios){
            if (u.getCorreo().equalsIgnoreCase(usuario.getCorreo())){
                return false;
            }
        }
        usuarios.add(usuario);
        return false;
    }

    public boolean iniciarSesion (String correo, String contrasena){
        for (Usuario u: usuarios){
            if (u.getCorreo().equalsIgnoreCase(correo) && u.getContrasena().equalsIgnoreCase(contrasena)){
                usuarioActual = u;
                return true;
            }
        }
        return false;
    }

    public Usuario obtenerUsuarioActual() {
        return usuarioActual;
    }

    public boolean actualizarPerfil(String nombre, String correo, String barrio){
        if (usuarioActual == null) {
            return false;
        }

        if (nombre.trim().isEmpty() || correo.trim().isEmpty() || barrio.trim().isEmpty()){
            return false;
        }

        for (Usuario u: usuarios){
            if (u != usuarioActual && u.getCorreo().equalsIgnoreCase(correo)){
                return false;
            }
        }
        usuarioActual.setNombre(nombre);
        usuarioActual.setCorreo(correo);
        usuarioActual.setBarrio(barrio);

        return true;
    }

    public void cerrarSesion(){
        usuarioActual = null;
    }
}
