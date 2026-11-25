package udh.edu.vecired.Controller;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import udh.edu.vecired.Database.AppDatabase;
import udh.edu.vecired.Models.CategoriasAdapter;
import udh.edu.vecired.Models.Publicacion;
import udh.edu.vecired.Models.Usuario;
import udh.edu.vecired.R;

public class EditarPublicacionActivity extends AppCompatActivity {

    private EditText etTitulo, etDescripcion, etEstado, etUbicacion;
    private Spinner spCategoria;

    private Button btnGuardarCambios, btnCancelarEdicion;

    private int idPublicacion;
    private AppDatabase database;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private UsuarioController usuarioController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_editar_publicacion);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        usuarioController = new UsuarioController(this);

        etTitulo = findViewById(R.id.etEditarTitulo);
        etDescripcion = findViewById(R.id.etEditarDescripcion);
        spCategoria = findViewById(R.id.spEditarCategoria);
        etEstado = findViewById(R.id.etEditarEstado);
        etUbicacion = findViewById(R.id.etEditarUbicacion);

        btnGuardarCambios = findViewById(R.id.btnGuardarCambios);
        btnCancelarEdicion = findViewById(R.id.btnCancelarEdicion);

        idPublicacion = getIntent().getIntExtra("idPublicacion", -1);

        database = AppDatabase.getDatabase(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, CategoriasAdapter.obtenerCategorias());

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spCategoria.setAdapter(adapter);

        cargarPublicacion();

        btnCancelarEdicion.setOnClickListener(v -> finish());

        btnGuardarCambios.setOnClickListener(v -> guardarCambios());
    }

    private void cargarPublicacion() {

        if (idPublicacion == -1) {
            Toast.makeText(this, getString(R.string.error_publicacion_no_valida),
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        executor.execute(() -> {
            Publicacion publicacion = database.publicacionDao().buscarPorId(idPublicacion);
            runOnUiThread(() -> {

                if (publicacion == null) {
                    Toast.makeText(this, getString(R.string.error_publicacion_no_encontrada),
                            Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                etTitulo.setText(publicacion.getTitulo());
                etDescripcion.setText(publicacion.getDescripcion());

                ArrayAdapter<String> adapter = (ArrayAdapter<String>) spCategoria.getAdapter();

                int posicion = adapter.getPosition(publicacion.getCategoria());

                if (posicion == -1) {
                    adapter.add(publicacion.getCategoria());
                    posicion = adapter.getPosition(publicacion.getCategoria());
                }

                spCategoria.setSelection(posicion);
                etEstado.setText(publicacion.getEstado());
                etUbicacion.setText(publicacion.getUbicacion());
            });
        });
    }

    private void guardarCambios() {

        String titulo = etTitulo.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        String estado = etEstado.getText().toString().trim();
        String ubicacion = etUbicacion.getText().toString().trim();

        if (titulo.isEmpty()) {
            etTitulo.setError(getString(R.string.error_titulo_publicacion));
            etTitulo.requestFocus();
            return;
        }

        if (descripcion.isEmpty()) {
            etDescripcion.setError(getString(R.string.error_descripcion_publicacion));
            etDescripcion.requestFocus();
            return;
        }

        if (spCategoria.getSelectedItemPosition() == 0) {
            Toast.makeText(this, getString(R.string.error_categoria_publicacion),
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String categoria = spCategoria.getSelectedItem().toString();
        if (estado.isEmpty()) {
            etEstado.setError(getString(R.string.error_estado_publicacion));
            etEstado.requestFocus();
            return;
        }

        if (ubicacion.isEmpty()) {
            etUbicacion.setError(getString(R.string.error_ubicacion));
            etUbicacion.requestFocus();
            return;
        }

        Usuario usuario = usuarioController.obtenerUsuarioActual();
        if (usuario == null) {
            Toast.makeText(this, getString(R.string.error_sesion_edicion),
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        executor.execute(() -> {
            Publicacion publicacion = database.publicacionDao().buscarPorId(idPublicacion);

            if (publicacion == null || publicacion.getPropietarioId() != usuario.getId()) {
                runOnUiThread(() -> {
                    Toast.makeText(this, getString(R.string.error_permiso_edicion),
                            Toast.LENGTH_SHORT).show();
                    finish();
                });
                return;
            }

            publicacion.setTitulo(titulo);
            publicacion.setDescripcion(descripcion);
            publicacion.setCategoria(categoria);
            publicacion.setEstado(estado);
            publicacion.setUbicacion(ubicacion);

            database.publicacionDao().actualizar(publicacion);

            runOnUiThread(() -> {
                Toast.makeText(this, getString(R.string.mensaje_publicacion_actualizada),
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