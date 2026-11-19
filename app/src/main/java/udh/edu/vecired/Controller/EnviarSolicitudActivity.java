package udh.edu.vecired.Controller;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import udh.edu.vecired.Database.AppDatabase;
import udh.edu.vecired.Models.Solicitud;
import udh.edu.vecired.Models.Usuario;
import udh.edu.vecired.R;

public class EnviarSolicitudActivity extends AppCompatActivity {

    private RadioGroup rgTipoSolicitud;
    private EditText etMensaje;
    private Button btnEnviar, btnCancelar;

    private AppDatabase database;
    private UsuarioController usuarioController;

    private int publicacionId;
    private int propietarioId;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_enviar_solicitud);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        rgTipoSolicitud = findViewById(R.id.rgTipoSolicitud);
        etMensaje = findViewById(R.id.etMensajeSolicitud);
        btnEnviar = findViewById(R.id.btnEnviarSolicitud);
        btnCancelar = findViewById(R.id.btnCancelarSolicitud);

        database = AppDatabase.getDatabase(this);
        usuarioController = new UsuarioController(this);

        publicacionId = getIntent().getIntExtra("publicacionId", -1);
        propietarioId = getIntent().getIntExtra("propietarioId", -1);

        btnCancelar.setOnClickListener(v -> finish());

        btnEnviar.setOnClickListener(v -> enviarSolicitud());
    }

    private void enviarSolicitud() {

        Usuario usuario = usuarioController.obtenerUsuarioActual();

        if (usuario == null) {
            Toast.makeText(this,
                    "Debes iniciar sesión",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (publicacionId == -1 || propietarioId == -1) {
            Toast.makeText(this,
                    "No se encontró la publicación",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (usuario.getId() == propietarioId) {
            Toast.makeText(this,
                    "No puedes solicitar tu propia publicación",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int seleccionado = rgTipoSolicitud.getCheckedRadioButtonId();

        if (seleccionado == -1) {
            Toast.makeText(this,
                    "Selecciona el tipo de solicitud",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String tipo = seleccionado == R.id.rbPrestamo
                ? "PRESTAMO" : "INTERCAMBIO";

        String mensaje = etMensaje.getText().toString().trim();

        if (mensaje.isEmpty()) {
            etMensaje.setError("Escribe un mensaje");
            return;
        }

        btnEnviar.setEnabled(false);

        executor.execute(() -> {

            Solicitud existente = database.solicitudDao()
                    .buscarSolicitudPendiente(publicacionId, usuario.getId());

            if (existente != null) {
                runOnUiThread(() -> {
                    btnEnviar.setEnabled(true);
                    Toast.makeText(this,
                            "Ya tienes una solicitud pendiente para esta publicación",
                            Toast.LENGTH_LONG).show();
                });
                return;
            }

            Solicitud solicitud = new Solicitud();

            solicitud.setPublicacionId(publicacionId);
            solicitud.setSolicitanteId(usuario.getId());
            solicitud.setPropietarioId(propietarioId);
            solicitud.setTipoSolicitud(tipo);
            solicitud.setMensaje(mensaje);
            solicitud.setEstado("PENDIENTE");

            String fecha = new SimpleDateFormat(
                    "dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

            solicitud.setFechaSolicitud(fecha);

            database.solicitudDao().insertar(solicitud);

            runOnUiThread(() -> {
                Toast.makeText(this, "Solicitud enviada correctamente",
                        Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}