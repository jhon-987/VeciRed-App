package udh.edu.vecired.Controller;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import udh.edu.vecired.Models.Usuario;
import udh.edu.vecired.R;

public class EditarPerfilActivity extends AppCompatActivity {

    private EditText etNombre, etCorreo, etDireccion;
    private Button btnGuardar, btnCancelar;
    private UsuarioController usuarioController;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_editar_perfil);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        usuarioController = new UsuarioController(this);

        etNombre = findViewById(R.id.etEditarNombrePerfil);
        etCorreo = findViewById(R.id.etEditarCorreoPerfil);
        etDireccion = findViewById(R.id.etEditarDireccionPerfil);

        btnGuardar = findViewById(R.id.btnGuardarPerfil);
        btnCancelar = findViewById(R.id.btnCancelarEdicionPerfil);

        cargarDatos();

        btnGuardar.setOnClickListener(v -> guardarCambios());
        btnCancelar.setOnClickListener(v -> finish());
    }
    private void cargarDatos() {
        Usuario usuario = usuarioController.obtenerUsuarioActual();

        if (usuario == null) {
            Toast.makeText(this, R.string.error_sesion_perfil,
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etNombre.setText(usuario.getNombre());
        etCorreo.setText(usuario.getCorreo());
        etDireccion.setText(usuario.getDireccion());
    }

    private void guardarCambios() {

        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String direccion = etDireccion.getText().toString().trim();

        if (nombre.isEmpty() || correo.isEmpty() || direccion.isEmpty()) {
            Toast.makeText(this, R.string.error_campos_perfil,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            Toast.makeText(this, R.string.error_correo_invalido,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        usuarioController.actualizarPerfil(
                nombre,
                correo,
                direccion,
                resultado -> {
                    if (resultado) {
                        Toast.makeText(this,
                                R.string.mensaje_perfil_actualizado,
                                Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        Toast.makeText(this,
                                R.string.error_actualizar_perfil,
                                Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }
}