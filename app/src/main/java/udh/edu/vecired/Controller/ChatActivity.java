package udh.edu.vecired.Controller;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import udh.edu.vecired.Database.AppDatabase;
import udh.edu.vecired.Models.Mensaje;
import udh.edu.vecired.Models.Usuario;
import udh.edu.vecired.R;
import udh.edu.vecired.Views.MensajesAdapter;

public class ChatActivity extends AppCompatActivity {

    private TextView txtNombreChat;
    private EditText edtMensaje;
    private ImageButton btnEnviarMensaje;
    private RecyclerView rvMensajes;

    private AppDatabase db;
    private MensajesAdapter adapter;
    private List<Mensaje> listaMensajes = new ArrayList<>();

    private UsuarioController usuarioController;
    private int usuarioActualId;
    private int receptorId;

    private ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_chat);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        txtNombreChat = findViewById(R.id.txtNombreChat);
        edtMensaje = findViewById(R.id.edtMensaje);
        btnEnviarMensaje = findViewById(R.id.btnEnviarMensaje);
        rvMensajes = findViewById(R.id.rvMensajes);

        usuarioController = new UsuarioController(this);
        Usuario usuarioActual = usuarioController.obtenerUsuarioActual();

        if (usuarioActual == null) {
            Toast.makeText(this, "Debes iniciar sesión", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        usuarioActualId = usuarioActual.getId();

        receptorId = getIntent().getIntExtra("receptorId", -1);
        String nombreReceptor = getIntent().getStringExtra("nombreUsuario");

        if (receptorId == -1 || receptorId == usuarioActualId) {
            Toast.makeText(this, "Usuario no válido", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtNombreChat.setText(nombreReceptor != null
                ? nombreReceptor : "Chat");

        db = AppDatabase.getDatabase(this);

        adapter = new MensajesAdapter(listaMensajes, usuarioActualId);

        rvMensajes.setLayoutManager(new LinearLayoutManager(this));
        rvMensajes.setAdapter(adapter);

        cargarMensajes();

        btnEnviarMensaje.setOnClickListener(v -> enviarMensaje());
    }

    private void cargarMensajes() {

        executor.execute(() -> {

            List<Mensaje> mensajes = db.mensajeDao()
                    .obtenerConversacion(usuarioActualId, receptorId);

            db.mensajeDao().marcarComoLeidos(receptorId, usuarioActualId);

            runOnUiThread(() -> {

                listaMensajes.clear();
                listaMensajes.addAll(mensajes);

                adapter.notifyDataSetChanged();

                if (!listaMensajes.isEmpty()) {
                    rvMensajes.scrollToPosition(listaMensajes.size() - 1);
                }
            });
        });
    }

    private void enviarMensaje() {

        String contenido = edtMensaje.getText().toString().trim();

        if (contenido.isEmpty()) {
            return;
        }

        String fecha = new SimpleDateFormat(
                "dd/MM/yyyy HH:mm",
                Locale.getDefault()
        ).format(new Date());

        Mensaje mensaje = new Mensaje(
                usuarioActualId,
                receptorId,
                contenido,
                fecha,
                false
        );

        edtMensaje.setText("");

        executor.execute(() -> {

            db.mensajeDao().insertar(mensaje);

            List<Mensaje> mensajes = db.mensajeDao()
                    .obtenerConversacion(usuarioActualId, receptorId);

            runOnUiThread(() -> {

                listaMensajes.clear();
                listaMensajes.addAll(mensajes);

                adapter.notifyDataSetChanged();

                rvMensajes.scrollToPosition(listaMensajes.size() - 1);
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}