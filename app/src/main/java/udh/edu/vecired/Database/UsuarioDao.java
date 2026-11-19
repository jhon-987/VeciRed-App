package udh.edu.vecired.Database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import udh.edu.vecired.Models.Usuario;

@Dao
public interface UsuarioDao {

    @Insert
    void insertar(Usuario usuario);

    @Update
    void actualizar(Usuario usuario);

    @Query("SELECT * FROM usuarios")
    List<Usuario> ObtenerTodos();

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    Usuario buscarPorCorreo(String correo);

    @Query("SELECT * FROM usuarios WHERE correo = :correo AND contrasena = :contrasena LIMIT 1")
    Usuario iniciarSesion(String correo, String contrasena);

    @Query("SELECT * FROM usuarios WHERE id = :usuarioId LIMIT 1")
    Usuario buscarPorId(int usuarioId);
}
