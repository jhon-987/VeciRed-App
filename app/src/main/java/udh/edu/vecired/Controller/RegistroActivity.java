package udh.edu.vecired.Controller;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import udh.edu.vecired.Models.Usuario;
import udh.edu.vecired.R;

public class RegistroActivity extends AppCompatActivity {

    EditText etNombre, etCorreo, etPassword, etDireccion;
    CheckBox cbTerminos;
    Button btnRegistrar, btnVolverLogin;

    private UsuarioController usuarioController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registro);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        usuarioController = new UsuarioController(this);
        etNombre = findViewById(R.id.etNombre);
        etCorreo = findViewById(R.id.etCorreo);
        etPassword = findViewById(R.id.etPassword);
        etDireccion = findViewById(R.id.etDireccion);
        cbTerminos = findViewById(R.id.cbTerminos);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        btnVolverLogin = findViewById(R.id.btnVolverLogin);

        btnRegistrar.setOnClickListener(v -> validarRegistro());

        btnVolverLogin.setOnClickListener(v -> {
            finish();
        });
    }
    public  void validarRegistro() {
        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String password = etPassword.getText().toString();
        String direccion = etDireccion.getText().toString().trim();

        if (nombre.isEmpty()){
            etNombre.setError(getString(R.string.error_nombre));
            etNombre.requestFocus();
            return;
        }

        if (correo.isEmpty()) {
            etCorreo.setError(getString(R.string.error_correo));
            etCorreo.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreo.setError(getString(R.string.error_correo_invalido));
            etCorreo.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError(getString(R.string.error_password));
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 6){
            etPassword.setError(getString(R.string.error_password_corta));
            etPassword.requestFocus();
            return;
        }

        if (direccion.isEmpty()) {
            etDireccion.setError(getString(R.string.error_direccion));
            etDireccion.requestFocus();
            return;
        }

        if (!cbTerminos.isChecked()) {
            Toast.makeText(this, R.string.error_terminos,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Usuario usuario = new Usuario(nombre, correo, password, direccion);

        usuarioController.registrarUsuario(usuario,resultado -> {

            if (resultado) {
                Toast.makeText(this, R.string.registro_exitoso,
                        Toast.LENGTH_LONG).show();
                finish();

            } else {
                Toast.makeText(this, R.string.error_correo_registrado,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}