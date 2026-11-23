
package udh.edu.vecired.Controller;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import udh.edu.vecired.Models.Usuario;
import udh.edu.vecired.R;
import udh.edu.vecired.Views.ValoracionesAdapter;

public class PerfilActivity extends AppCompatActivity {

    private TextView tvInicialPerfil, tvNombrePerfil, tvCorreoPerfil, tvBarrioPerfil,
            tvPromedioValoraciones, tvCantidadValoraciones, tvSinValoraciones;

    private Button btnEditar;

    private RecyclerView rvValoraciones;

    private ValoracionController valoracionController;
    private UsuarioController usuarioController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_perfil);

        usuarioController = new UsuarioController(this);
        valoracionController = new ValoracionController(this);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        tvInicialPerfil = findViewById(R.id.tvInicialPerfil);
        tvNombrePerfil = findViewById(R.id.tvNombrePerfil);
        tvCorreoPerfil = findViewById(R.id.tvCorreoPerfil);
        tvBarrioPerfil = findViewById(R.id.tvBarrioPerfil);
        tvPromedioValoraciones = findViewById(R.id.tvPromedioValoraciones);
        tvCantidadValoraciones = findViewById(R.id.tvCantidadValoraciones);
        rvValoraciones = findViewById(R.id.rvValoraciones);
        tvSinValoraciones = findViewById(R.id.tvSinValoraciones);

        rvValoraciones.setLayoutManager(new LinearLayoutManager(this));

        btnEditar = findViewById(R.id.btnEditarPerfil);

        btnEditar.setOnClickListener(v -> mostrarDialogoEdicion());

        cargarDatosPerfil();

        Button btnVolver = findViewById(R.id.btnVolverPerfil);

        btnVolver.setOnClickListener(v -> finish());
    }

    private void cargarDatosPerfil() {

        Usuario usuario = usuarioController.obtenerUsuarioActual();

        if (usuario == null) {
            Toast.makeText(this,
                    "No hay usuario con sesión iniciada",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        tvNombrePerfil.setText(usuario.getNombre());
        tvCorreoPerfil.setText(usuario.getCorreo());
        tvBarrioPerfil.setText("Barrio: " + usuario.getBarrio());
        cargarValoraciones(usuario.getId());

        if (usuario.getNombre() != null
                && !usuario.getNombre().trim().isEmpty()) {

            tvInicialPerfil.setText(
                    usuario.getNombre().trim()
                            .substring(0, 1).toUpperCase()
            );
        }
    }

    private void mostrarDialogoEdicion() {

        Usuario usuario = usuarioController.obtenerUsuarioActual();

        if (usuario == null) {
            return;
        }

        LinearLayout contenedor = new LinearLayout(this);
        contenedor.setOrientation(LinearLayout.VERTICAL);
        contenedor.setPadding(40, 10, 40, 0);

        EditText etNombre = new EditText(this);
        etNombre.setHint("Nombre completo");
        etNombre.setSingleLine(true);
        etNombre.setText(usuario.getNombre());

        EditText etCorreo = new EditText(this);
        etCorreo.setHint("Correo electrónico");
        etCorreo.setSingleLine(true);
        etCorreo.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT
                        | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );
        etCorreo.setText(usuario.getCorreo());

        EditText etBarrio = new EditText(this);
        etBarrio.setHint("Barrio");
        etBarrio.setSingleLine(true);
        etBarrio.setText(usuario.getBarrio());

        contenedor.addView(etNombre);
        contenedor.addView(etCorreo);
        contenedor.addView(etBarrio);

        new AlertDialog.Builder(this)
                .setTitle("Editar perfil")
                .setView(contenedor)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Guardar", (dialog, which) -> {

                    String nombre = etNombre.getText().toString().trim();
                    String correo = etCorreo.getText().toString().trim();
                    String barrio = etBarrio.getText().toString().trim();

                    if (nombre.isEmpty()
                            || correo.isEmpty()
                            || barrio.isEmpty()) {

                        Toast.makeText(this,
                                "Completa todos los campos",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!android.util.Patterns.EMAIL_ADDRESS
                            .matcher(correo).matches()) {

                        Toast.makeText(this,
                                "Ingresa un correo válido",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    usuarioController.actualizarPerfil(
                            nombre,
                            correo,
                            barrio,
                            resultado -> {

                                if (resultado) {

                                    cargarDatosPerfil();

                                    Toast.makeText(this,
                                            "Perfil actualizado correctamente",
                                            Toast.LENGTH_SHORT).show();

                                } else {

                                    Toast.makeText(this,
                                            "No se pudo actualizar. Verifica el correo.",
                                            Toast.LENGTH_SHORT).show();
                                }
                            }
                    );
                }).show();
    }

    private void cargarValoraciones(int usuarioId) {

        valoracionController.obtenerPromedio(usuarioId, promedio -> {

            if (promedio != null) {
                tvPromedioValoraciones.setText(
                        String.format(java.util.Locale.getDefault(),
                                "%.1f / 5 ★", promedio)
                );
            } else {
                tvPromedioValoraciones.setText("Sin calificaciones");
            }
        });

        valoracionController.contarValoraciones(usuarioId, cantidad -> {

            tvCantidadValoraciones.setText(
                    cantidad + (cantidad == 1 ? " valoración" : " valoraciones")
            );
        });

        valoracionController.obtenerValoracion(usuarioId, valoraciones -> {

            if (valoraciones == null || valoraciones.isEmpty()) {

                rvValoraciones.setVisibility(View.GONE);
                tvSinValoraciones.setVisibility(View.VISIBLE);

            } else {

                rvValoraciones.setVisibility(View.VISIBLE);
                tvSinValoraciones.setVisibility(View.GONE);

                ValoracionesAdapter adapter =
                        new ValoracionesAdapter(valoraciones);

                rvValoraciones.setAdapter(adapter);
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