
package udh.edu.vecired.Controller;

import android.os.Bundle;
import android.text.InputType;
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

import java.util.Locale;
import udh.edu.vecired.Models.Usuario;
import udh.edu.vecired.R;
import udh.edu.vecired.Views.ValoracionesAdapter;

public class PerfilActivity extends AppCompatActivity {

    private TextView tvInicialPerfil, tvNombrePerfil, tvCorreoPerfil, tvDireccionPerfil, tvPromedioValoraciones,
            tvCantidadValoraciones, tvSinValoraciones;

    private Button btnEditar;
    private RecyclerView rvValoraciones;

    private ValoracionController valoracionController;
    private UsuarioController usuarioController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_perfil);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        usuarioController = new UsuarioController(this);
        valoracionController = new ValoracionController(this);
        tvInicialPerfil = findViewById(R.id.tvInicialPerfil);
        tvNombrePerfil = findViewById(R.id.tvNombrePerfil);
        tvCorreoPerfil = findViewById(R.id.tvCorreoPerfil);
        tvDireccionPerfil = findViewById(R.id.tvDireccionPerfil);

        tvPromedioValoraciones = findViewById(R.id.tvPromedioValoraciones);
        tvCantidadValoraciones = findViewById(R.id.tvCantidadValoraciones);
        rvValoraciones = findViewById(R.id.rvValoraciones);
        tvSinValoraciones = findViewById(R.id.tvSinValoraciones);

        rvValoraciones.setLayoutManager(new LinearLayoutManager(this));

        btnEditar = findViewById(R.id.btnEditarPerfil);
        btnEditar.setOnClickListener(v -> mostrarDialogoEdicion());

        Button btnVolver = findViewById(R.id.btnVolverPerfil);
        btnVolver.setOnClickListener(v -> finish());

        cargarDatosPerfil();
    }

    private void cargarDatosPerfil() {
        Usuario usuario = usuarioController.obtenerUsuarioActual();

        if (usuario == null) {
            Toast.makeText(this, R.string.error_sesion_perfil, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvNombrePerfil.setText(usuario.getNombre());
        tvCorreoPerfil.setText(usuario.getCorreo());

        tvDireccionPerfil.setText(getString(R.string.perfil_direccion_formato, usuario.getDireccion())
        );

        cargarValoraciones(usuario.getId());

        if (usuario.getNombre() != null && !usuario.getNombre().trim().isEmpty()) {
            tvInicialPerfil.setText(usuario.getNombre().trim().substring(0, 1).toUpperCase());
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
        etNombre.setHint(R.string.nombre_completo);
        etNombre.setSingleLine(true);
        etNombre.setText(usuario.getNombre());

        EditText etCorreo = new EditText(this);
        etCorreo.setHint(R.string.correo);
        etCorreo.setSingleLine(true);
        etCorreo.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );
        etCorreo.setText(usuario.getCorreo());

        EditText etDireccion = new EditText(this);
        etDireccion.setHint(R.string.direccion);
        etDireccion.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        );
        etDireccion.setMinLines(2);
        etDireccion.setText(usuario.getDireccion());

        contenedor.addView(etNombre);
        contenedor.addView(etCorreo);
        contenedor.addView(etDireccion);

        new AlertDialog.Builder(this)
                .setTitle(R.string.perfil_editar)
                .setView(contenedor)
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.guardar_cambios,
                        (dialog, which) -> {

                            String nombre = etNombre.getText()
                                    .toString().trim();

                            String correo = etCorreo.getText()
                                    .toString().trim();

                            String direccion = etDireccion.getText()
                                    .toString().trim();

                            if (nombre.isEmpty()
                                    || correo.isEmpty()
                                    || direccion.isEmpty()) {

                                Toast.makeText(this,
                                        R.string.error_campos_perfil,
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }

                            if (!android.util.Patterns.EMAIL_ADDRESS
                                    .matcher(correo).matches()) {

                                Toast.makeText(this,
                                        R.string.error_correo_invalido,
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }

                            usuarioController.actualizarPerfil(
                                    nombre,
                                    correo,
                                    direccion,
                                    resultado -> {

                                        if (resultado) {

                                            cargarDatosPerfil();

                                            Toast.makeText(this,
                                                    R.string.mensaje_perfil_actualizado,
                                                    Toast.LENGTH_SHORT).show();

                                        } else {

                                            Toast.makeText(this,
                                                    R.string.error_actualizar_perfil,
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
                        String.format(Locale.getDefault(),
                                "%.1f / 5 ★", promedio)
                );
            } else {

                tvPromedioValoraciones.setText(
                        R.string.perfil_sin_calificaciones);
            }
        });
        valoracionController.contarValoraciones(usuarioId, cantidad -> {
            tvCantidadValoraciones.setText(
                    getResources().getQuantityString(
                            R.plurals.cantidad_valoraciones, cantidad, cantidad
                    )
            );
        });

        valoracionController.obtenerValoracion(usuarioId, valoraciones -> {

            if (valoraciones == null || valoraciones.isEmpty()) {

                rvValoraciones.setVisibility(View.GONE);
                tvSinValoraciones.setVisibility(View.VISIBLE);

            } else {
                rvValoraciones.setVisibility(View.VISIBLE);
                tvSinValoraciones.setVisibility(View.GONE);

                ValoracionesAdapter adapter = new ValoracionesAdapter(valoraciones);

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
