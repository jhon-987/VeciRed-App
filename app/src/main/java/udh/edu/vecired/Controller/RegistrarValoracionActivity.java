package udh.edu.vecired.Controller;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import udh.edu.vecired.Models.Valoracion;
import udh.edu.vecired.R;

public class RegistrarValoracionActivity extends AppCompatActivity {

    private RatingBar ratingBar;
    private EditText etComentario;
    private Button btnGuardarValoracion, btnCancelarValoracion;

    private int solicitudId;
    private int usuarioValoradorId;
    private int usuarioValoradoId;

    private ValoracionController valoracionController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registrar_valoracion);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ratingBar = findViewById(R.id.ratingBar);
        etComentario = findViewById(R.id.etComentarioValoracion);
        btnGuardarValoracion = findViewById(R.id.btnGuardarValoracion);
        btnCancelarValoracion = findViewById(R.id.btnCancelarValoracion);

        solicitudId = getIntent().getIntExtra("solicitudId", -1);
        usuarioValoradorId = getIntent().getIntExtra("usuarioValoradorId", -1);
        usuarioValoradoId = getIntent().getIntExtra("usuarioValoradoId", -1);

        valoracionController = new ValoracionController(this);
        if (solicitudId <= 0 || usuarioValoradorId <= 0 || usuarioValoradoId <= 0) {
            Toast.makeText(this, "Datos de valoración inválidos",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnCancelarValoracion.setOnClickListener(v -> finish());
        btnGuardarValoracion.setOnClickListener(v -> guardarValoracion());
    }

    private void guardarValoracion() {

        int calificacion = (int) ratingBar.getRating();
        String comentario = etComentario.getText().toString().trim();

        if (calificacion < 1 || calificacion > 5) {
            Toast.makeText(this, "Selecciona una calificación",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Valoracion valoracion = new Valoracion();
        valoracion.setSolicitudId(solicitudId);
        valoracion.setUsuarioValoradorId(usuarioValoradorId);
        valoracion.setUsuarioValoradoId(usuarioValoradoId);
        valoracion.setCalificacion(calificacion);
        valoracion.setComentario(comentario);
        valoracion.setFechaValoracion(
                new SimpleDateFormat("dd/MM/yyyy HH:mm",
                        Locale.getDefault()).format(new Date())
        );
        btnGuardarValoracion.setEnabled(false);

        valoracionController.registrarValoracion(valoracion, resultado -> {

            btnGuardarValoracion.setEnabled(true);

            if (resultado) {
                Toast.makeText(this, "Valoración registrada correctamente",
                        Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this,
                        "No se pudo registrar. Verifica que la solicitud esté completada o" +
                                "que no hayas calificado antes.", Toast.LENGTH_LONG).show();
            }
        });
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (valoracionController != null) {
            valoracionController.cerrar();
        }
    }
}