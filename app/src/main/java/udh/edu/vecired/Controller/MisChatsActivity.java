package udh.edu.vecired.Controller;

import android.content.Intent;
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
import udh.edu.vecired.Models.Conversacion;
import udh.edu.vecired.Models.Mensaje;
import udh.edu.vecired.Models.Usuario;
import udh.edu.vecired.R;
import udh.edu.vecired.Views.ConversacionesAdapter;

public class MisChatsActivity extends AppCompatActivity {

    private RecyclerView rvConversaciones;
    private AppDatabase db;
    private ConversacionesAdapter adapter;

    private List<Conversacion> listaConversaciones = new ArrayList<>();

    private UsuarioController usuarioController;
    private int usuarioActualId;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mis_chats);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        rvConversaciones = findViewById(R.id.rvConversaciones);

        usuarioController = new UsuarioController(this);

        Usuario usuario = usuarioController.obtenerUsuarioActual();

        if (usuario == null) {
            Toast.makeText(this,
                    "Debes iniciar sesión",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        usuarioActualId = usuario.getId();

        db = AppDatabase.getDatabase(this);

        adapter = new ConversacionesAdapter(
                listaConversaciones,
                conversacion -> abrirChat(conversacion)
        );

        rvConversaciones.setLayoutManager(
                new LinearLayoutManager(this));

        rvConversaciones.setAdapter(adapter);

        cargarConversaciones();
    }

    private void cargarConversaciones() {

        executor.execute(() -> {

            List<Integer> usuarios = db.mensajeDao()
                    .obtenerUsuariosConversacion(usuarioActualId);

            List<Conversacion> conversaciones = new ArrayList<>();

            for (int otroUsuarioId : usuarios) {

                Usuario otroUsuario = db.usuarioDao()
                        .buscarPorId(otroUsuarioId);

                Mensaje ultimoMensaje = db.mensajeDao()
                        .obtenerUltimoMensaje(
                                usuarioActualId,
                                otroUsuarioId
                        );

                if (otroUsuario != null && ultimoMensaje != null) {

                    conversaciones.add(new Conversacion(
                            otroUsuarioId,
                            otroUsuario.getNombre(),
                            ultimoMensaje.getContenido(),
                            ultimoMensaje.getFecha()
                    ));
                }
            }

            runOnUiThread(() -> {

                listaConversaciones.clear();
                listaConversaciones.addAll(conversaciones);

                adapter.notifyDataSetChanged();
            });
        });
    }

    private void abrirChat(Conversacion conversacion) {

        Intent intent = new Intent(
                MisChatsActivity.this,
                ChatActivity.class
        );

        intent.putExtra("receptorId",
                conversacion.getUsuarioId());

        intent.putExtra("nombreUsuario",
                conversacion.getNombreUsuario());

        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (db != null && usuarioActualId > 0) {
            cargarConversaciones();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}