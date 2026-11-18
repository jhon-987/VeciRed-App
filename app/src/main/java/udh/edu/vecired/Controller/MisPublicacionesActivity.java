package udh.edu.vecired.Controller;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import udh.edu.vecired.Database.AppDatabase;
import udh.edu.vecired.Models.Publicacion;
import udh.edu.vecired.Models.Usuario;
import udh.edu.vecired.R;
import udh.edu.vecired.Views.PublicacionAdapter;

public class MisPublicacionesActivity extends AppCompatActivity {

    private RecyclerView rvMisPublicaciones;
    private PublicacionAdapter adapter;
    private AppDatabase database;
    private UsuarioController usuarioController;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mis_publicaciones);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        database = AppDatabase.getDatabase(this);
        usuarioController = new UsuarioController(this);

        rvMisPublicaciones = findViewById(R.id.rvMisPublicaciones);
        rvMisPublicaciones.setLayoutManager(
                new LinearLayoutManager(this));
    }

    private void cargarMisPublicaciones() {
        Usuario usuario = usuarioController.obtenerUsuarioActual();

        if (usuario == null) {
            Toast.makeText(this,
                    "No hay sesion iniciada", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        executor.execute(() -> {
            List<Publicacion> publicaciones = database.publicacionDao().obtenerPorPropietario(usuario.getId());

            runOnUiThread(() -> {
                adapter = new PublicacionAdapter(
                        new ArrayList<>(publicaciones));
                rvMisPublicaciones.setAdapter(adapter);

                if (publicaciones.isEmpty()){
                    Toast.makeText(this,
                            "Todavia no tiene publicaciones",
                            Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
    @Override
    protected void onResume() {
        super.onResume();
        cargarMisPublicaciones();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}