package udh.edu.vecired.Database;


import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import udh.edu.vecired.Models.Mensaje;
import udh.edu.vecired.Models.Publicacion;
import udh.edu.vecired.Models.Solicitud;
import udh.edu.vecired.Models.Usuario;
import udh.edu.vecired.Models.Valoracion;

@Database(
        entities = {Usuario.class, Publicacion.class, Solicitud.class, Mensaje.class, Valoracion.class},
        version = 5,
        exportSchema = false
        )

public abstract class AppDatabase extends RoomDatabase {

    public abstract UsuarioDao usuarioDao();
    public abstract PublicacionDao publicacionDao();
    public abstract SolicitudDao solicitudDao();
    public abstract MensajeDao mensajeDao();
    public abstract ValoracionDao valoracionDao();

    private static AppDatabase INSTANCE;

    public static synchronized AppDatabase getDatabase(Context context) {

        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "vecired_database"
                    )
                    .fallbackToDestructiveMigration()
                    .build();
        }

        return INSTANCE;
    }
}
