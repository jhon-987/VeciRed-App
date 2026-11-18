package udh.edu.vecired.Controller;

import static android.app.ProgressDialog.show;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import udh.edu.vecired.Models.Usuario;
import udh.edu.vecired.R;

public class RegistroActivity extends AppCompatActivity {

    EditText etNombre, etCorreo, etPassword;
    Spinner spBarrio;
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
        spBarrio = findViewById(R.id.spBarrio);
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

        if (spBarrio.getSelectedItemPosition() == 0){
            Toast.makeText(this,
                    R.string.error_barrio, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!cbTerminos.isChecked()) {
            Toast.makeText(this, R.string.error_terminos,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String barrio = spBarrio.getSelectedItem().toString();

        Usuario usuario = new Usuario(nombre, correo, password, barrio);

        usuarioController.registrarUsuario(usuario,resultado -> {

            if (resultado) {

                Toast.makeText(this,
                        "Registro exitoso. Ahora inicia sesión.",
                        Toast.LENGTH_LONG).show();

                finish();

            } else {

                Toast.makeText(this,
                        "Este correo ya está registrado.",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}