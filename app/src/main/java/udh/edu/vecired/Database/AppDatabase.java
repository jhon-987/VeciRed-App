package udh.edu.vecired.Database;


import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import udh.edu.vecired.Models.Publicacion;
import udh.edu.vecired.Models.Usuario;

@Database(
        entities = {Usuario.class, Publicacion.class},
        version = 2,
        exportSchema = false
        )

public abstract class AppDatabase extends RoomDatabase {

    public abstract UsuarioDao usuarioDao();
    public abstract PublicacionDao publicacionDao();

    private static AppDatabase INSTANCE;

    private static final Migration MIGRATION_1_2 = new Migration(1,2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database) {
            database.execSQL(
                    "ALTER TABLE publicaciones " + "ADD COLUMN propietarioId INTEGER NOT NULL DEFAULT 0"
            );
        }
    };

    public static synchronized AppDatabase getDatabase(Context context){
        if (INSTANCE == null){
            INSTANCE = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    "vecired_database"
            )
                    .addMigrations(MIGRATION_1_2)
                    .build();
        }
        return INSTANCE;
    }
}
