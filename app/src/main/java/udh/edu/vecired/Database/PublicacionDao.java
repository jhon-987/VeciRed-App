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

    @Query("SELECT * FROM publicaciones WHERE propietarioId = :usuarioId ORDER BY id DESC")
    List<Publicacion> obtenerPorPropietario(int usuarioId);

    @Query("SELECT * FROM publicaciones " +
            "WHERE (:categoria = 'Todas las categorías' OR categoria = :categoria) " +
            "AND (titulo LIKE '%' || :texto || '%' COLLATE NOCASE " +
            "OR descripcion LIKE '%' || :texto || '%' COLLATE NOCASE) " +
            "ORDER BY id DESC")
    List<Publicacion> buscarPorTextoYCategoria(String texto, String categoria);
}
