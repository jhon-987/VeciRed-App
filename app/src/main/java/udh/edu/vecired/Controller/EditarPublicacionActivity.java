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

    private EditText etTitulo, etDescripcion;
    private EditText etEstado, etBarrio;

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
        etBarrio = findViewById(R.id.etEditarBarrio);

        btnGuardarCambios = findViewById(R.id.btnGuardarCambios);
        btnCancelarEdicion = findViewById(R.id.btnCancelarEdicion);

        idPublicacion = getIntent().getIntExtra("idPublicacion", -1);

        database = AppDatabase.getDatabase(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                CategoriasAdapter.obtenerCategorias()
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spCategoria.setAdapter(adapter);

        cargarPublicacion();

        btnCancelarEdicion.setOnClickListener(v -> {
            finish();
        });

        btnGuardarCambios.setOnClickListener(v -> {
            guardarCambios();
        });
    }

    private void cargarPublicacion() {

        if (idPublicacion == -1) {
            Toast.makeText(this, "Publicación no válida",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        executor.execute(() -> {

            Publicacion publicacion = database.publicacionDao()
                    .buscarPorId(idPublicacion);

            runOnUiThread(() -> {

                if (publicacion == null) {
                    Toast.makeText(this, "No se encontró la publicación",
                            Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                etTitulo.setText(publicacion.getTitulo());
                etDescripcion.setText(publicacion.getDescripcion());
                ArrayAdapter<String> adapter =
                        (ArrayAdapter<String>) spCategoria.getAdapter();

                int posicion = adapter.getPosition(publicacion.getCategoria());

                if (posicion == -1) {
                    adapter.add(publicacion.getCategoria());
                    posicion = adapter.getPosition(publicacion.getCategoria());
                }

                spCategoria.setSelection(posicion);
                etEstado.setText(publicacion.getEstado());
                etBarrio.setText(publicacion.getBarrio());
            });
        });
    }

    private void guardarCambios() {

        String titulo = etTitulo.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        if (spCategoria.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Selecciona una categoría",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        String categoria = spCategoria.getSelectedItem().toString();
        String estado = etEstado.getText().toString().trim();
        String barrio = etBarrio.getText().toString().trim();

        if (titulo.isEmpty() || descripcion.isEmpty()
                || categoria.isEmpty() || estado.isEmpty()
                || barrio.isEmpty()) {

            Toast.makeText(this, "Completa todos los campos",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Usuario usuario = usuarioController.obtenerUsuarioActual();

        if (usuario == null) {
            Toast.makeText(this, "Debes iniciar sesión",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        executor.execute(() -> {

            Publicacion publicacion = database.publicacionDao()
                    .buscarPorId(idPublicacion);

            if (publicacion == null ||
                    publicacion.getPropietarioId() != usuario.getId()) {

                runOnUiThread(() -> {
                    Toast.makeText(this, "No tienes permiso para editar",
                            Toast.LENGTH_SHORT).show();
                    finish();
                });
                return;
            }

            publicacion.setTitulo(titulo);
            publicacion.setDescripcion(descripcion);
            publicacion.setCategoria(categoria);
            publicacion.setEstado(estado);
            publicacion.setBarrio(barrio);

            database.publicacionDao().actualizar(publicacion);

            runOnUiThread(() -> {
                Toast.makeText(this, "Publicación actualizada",
                        Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}