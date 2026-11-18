package udh.edu.vecired.Database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import udh.edu.vecired.Models.Publicacion;

@Dao
public interface PublicacionDao {

    @Insert
    void insertar(Publicacion publicacion);

    @Query("SELECT * FROM publicaciones")
    List<Publicacion> obtenerTodas();

    @Query("SELECT * FROM publicaciones WHERE id = :id LIMIT 1")
    Publicacion buscarPorId(int id);

    @Query("SELECT * FROM publicaciones WHERE categoria = :categoria")
    List<Publicacion> buscarPorCategoria(String categoria);

    @Update
    void actualizar(Publicacion publicacion);

    @Delete
    void eliminar(Publicacion publicacion);
}
