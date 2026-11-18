package udh.edu.vecired.Controller;

import android.content.Intent;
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

import java.util.regex.Pattern;

import udh.edu.vecired.R;

public class LoginActivity extends AppCompatActivity {
    EditText etCorreo, etPassword;
    CheckBox cbRecordar;
    Button btnIngresar, btnRegistro;

    private UsuarioController usuarioController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        usuarioController = new UsuarioController(this);

        etCorreo = findViewById(R.id.etCorreo);
        etPassword = findViewById(R.id.etPassword);
        cbRecordar = findViewById(R.id.cbRecordar);
        btnIngresar = findViewById(R.id.btnIngresar);
        btnRegistro = findViewById(R.id.btnRegistro);

        btnIngresar.setOnClickListener(v -> validarLogin());

        btnRegistro.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegistroActivity.class);
            startActivity(intent);
        });
    }

    private void validarLogin() {

        String correo = etCorreo.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (correo.isEmpty()) {
            etCorreo.setError("Ingrese su correo electronico");
            etCorreo.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreo.setError("Ingrese un correo valido");
            etCorreo.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Ingrese su contraseña");
            etPassword.requestFocus();
            return;
        }

        usuarioController.iniciarSesion(correo, password, resultado -> {
            if (resultado) {

                Toast.makeText(this, "Bienvenido a VeciRed",
                        Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(this, MainActivity.class);
                startActivity(intent);
                finish();

            } else {

                Toast.makeText(this, "Correo o contraseña incorrectos",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

}