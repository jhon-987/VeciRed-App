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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import udh.edu.vecired.Database.AppDatabase;
import udh.edu.vecired.Models.Solicitud;
import udh.edu.vecired.Models.Usuario;
import udh.edu.vecired.R;
import udh.edu.vecired.Views.SolicitudesRecibidasAdapter;

public class SolicitudesRecibidasActivity extends AppCompatActivity {

    private AppDatabase database;
    private UsuarioController usuarioController;
    private SolicitudController solicitudController;
    private RecyclerView rvSolicitudes;
    private int usuarioActualId;
    private TextView tvSinSolicitudes;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_solicitudes_recibidas);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        database = AppDatabase.getDatabase(this);
        usuarioController = new UsuarioController(this);
        solicitudController = new SolicitudController(this);

        rvSolicitudes = findViewById(R.id.rvSolicitudesRecibidas);
        tvSinSolicitudes = findViewById(R.id.tvSinSolicitudes);

        rvSolicitudes.setLayoutManager(
                new LinearLayoutManager(this)
        );

        cargarSolicitudes();
    }

    private void cargarSolicitudes() {
        Usuario usuario = usuarioController.obtenerUsuarioActual();

        if (usuario == null) {
            Toast.makeText(this, "Debes iniciar sesión",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        usuarioActualId = usuario.getId();

        solicitudController.obtenerRecibidas(usuario.getId(), solicitudes -> {

            List<Usuario> usuarios = new ArrayList<>();

            executor.execute(() -> {
                for (Solicitud solicitud : solicitudes) {
                    Usuario solicitante = database.usuarioDao()
                            .buscarPorId(solicitud.getSolicitanteId());

                    usuarios.add(solicitante);
                }

                runOnUiThread(() -> {

                    if (solicitudes.isEmpty()) {
                        tvSinSolicitudes.setVisibility(View.VISIBLE);
                        rvSolicitudes.setVisibility(View.GONE);
                    } else {
                        tvSinSolicitudes.setVisibility(View.GONE);
                        rvSolicitudes.setVisibility(View.VISIBLE);

                        SolicitudesRecibidasAdapter adapter =
                                new SolicitudesRecibidasAdapter(
                                        solicitudes, usuarios, solicitudController, usuarioActualId
                                );

                        rvSolicitudes.setAdapter(adapter);
                    }
                });
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}