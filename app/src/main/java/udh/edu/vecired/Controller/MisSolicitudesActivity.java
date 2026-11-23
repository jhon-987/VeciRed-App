package udh.edu.vecired.Controller;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import udh.edu.vecired.Database.AppDatabase;
import udh.edu.vecired.Models.Publicacion;
import udh.edu.vecired.Models.Solicitud;
import udh.edu.vecired.Models.Usuario;
import udh.edu.vecired.R;
import udh.edu.vecired.Views.MisSolicitudesAdapter;

public class MisSolicitudesActivity extends AppCompatActivity {

    private AppDatabase database;
    private UsuarioController usuarioController;
    private SolicitudController solicitudController;
    private RecyclerView rvMisSolicitudes;
    private TextView tvSinSolicitudes;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mis_solicitudes);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        database = AppDatabase.getDatabase(this);
        usuarioController = new UsuarioController(this);
        solicitudController = new SolicitudController(this);

        rvMisSolicitudes = findViewById(R.id.rvMisSolicitudes);
        tvSinSolicitudes = findViewById(R.id.tvSinSolicitudes);

        rvMisSolicitudes.setLayoutManager(
                new LinearLayoutManager(this)
        );

        cargarSolicitudes();
    }

    private void cargarSolicitudes() {

        Usuario usuario = usuarioController.obtenerUsuarioActual();

        if (usuario == null) {
            Toast.makeText(this,
                    "Debes iniciar sesión",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        solicitudController.obtenerEnviadas(
                usuario.getId(),
                solicitudes -> {

                    executor.execute(() -> { List<Publicacion> publicaciones =
                                new java.util.ArrayList<>();

                        for (Solicitud solicitud : solicitudes) {

                            Publicacion publicacion = database.publicacionDao()
                                            .buscarPorId(solicitud.getPublicacionId());

                            publicaciones.add(publicacion);
                        }

                        runOnUiThread(() -> {

                            if (solicitudes.isEmpty()) {
                                tvSinSolicitudes.setVisibility(View.VISIBLE);
                                rvMisSolicitudes.setVisibility(View.GONE);

                            } else {
                                tvSinSolicitudes.setVisibility(View.GONE);
                                rvMisSolicitudes.setVisibility(View.VISIBLE);

                                MisSolicitudesAdapter adapter =
                                        new MisSolicitudesAdapter(solicitudes, publicaciones,
                                                usuario.getId()
                                        );

                                rvMisSolicitudes.setAdapter(adapter);
                            }
                        });
                    });
                }
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}