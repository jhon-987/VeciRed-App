package udh.edu.vecired.Controller;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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

public class CrearPublicacionActivity extends AppCompatActivity {

    private EditText etTitulo, etDescripcion, etUbicacion;
    private Spinner spCategoria;
    private ImageView ivImagen;
    private Uri imagenSeleccionada;
    private Button btnSeleccionarImagen, btnPublicar;

    private AppDatabase database;
    private UsuarioController usuarioController;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private ActivityResultLauncher<Intent> selectorImagen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_crear_publicacion);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        database = AppDatabase.getDatabase(this);
        usuarioController = new UsuarioController(this);

        etTitulo = findViewById(R.id.etTituloPublicacion);
        etDescripcion = findViewById(R.id.etDescripcionPublicacion);
        etUbicacion = findViewById(R.id.etUbicacionPublicacion);

        spCategoria = findViewById(R.id.spCategoriaPublicacion);
        ivImagen = findViewById(R.id.ivImagenPublicacion);

        btnSeleccionarImagen = findViewById(R.id.btnSeleccionarImagen);
        btnPublicar = findViewById(R.id.btnPublicar);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item,
                CategoriasAdapter.obtenerCategorias()
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spCategoria.setAdapter(adapter);

        selectorImagen = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), resultado -> {
                    if (resultado.getResultCode() == Activity.RESULT_OK
                            && resultado.getData() != null) {

                        Intent data = resultado.getData();
                        imagenSeleccionada = data.getData();

                        if (imagenSeleccionada != null) {
                            try {
                                final int flags = data.getFlags()
                                        & (Intent.FLAG_GRANT_READ_URI_PERMISSION
                                        | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

                                getContentResolver().takePersistableUriPermission(
                                        imagenSeleccionada,
                                        flags & Intent.FLAG_GRANT_READ_URI_PERMISSION
                                );

                                ivImagen.setImageURI(imagenSeleccionada);

                            } catch (SecurityException e) {
                                imagenSeleccionada = null;
                                Toast.makeText(this,
                                        getString(R.string.error_imagen_seleccion),
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                }
        );

        btnSeleccionarImagen.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("image/*");

            selectorImagen.launch(intent);
        });

        btnPublicar.setOnClickListener(v -> publicar());
    }

    private void publicar() {

        String titulo = etTitulo.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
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

        if (ubicacion.isEmpty()) {
            etUbicacion.setError(getString(R.string.error_ubicacion));
            etUbicacion.requestFocus();
            return;
        }

        if (spCategoria.getSelectedItemPosition() == 0) {
            Toast.makeText(this, getString(R.string.error_categoria_publicacion),
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String categoria = spCategoria.getSelectedItem().toString();
        Usuario usuario = usuarioController.obtenerUsuarioActual();

        if (usuario == null) {
            Toast.makeText(this, getString(R.string.error_sesion_publicacion),
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Publicacion nuevaPublicacion = new Publicacion();

        nuevaPublicacion.setTitulo(titulo);
        nuevaPublicacion.setDescripcion(descripcion);
        nuevaPublicacion.setCategoria(categoria);
        nuevaPublicacion.setEstado(getString(R.string.estado_ejemplo));
        nuevaPublicacion.setUbicacion(ubicacion);
        nuevaPublicacion.setPropietario(usuario.getNombre());
        nuevaPublicacion.setPropietarioId(usuario.getId());
        nuevaPublicacion.setImagenUri(imagenSeleccionada != null ? imagenSeleccionada.toString() : "");

        executor.execute(() -> {
            database.publicacionDao().insertar(nuevaPublicacion);

            runOnUiThread(() -> {

                Toast.makeText(this, getString(R.string.mensaje_publicacion_exitosa),
                        Toast.LENGTH_LONG).show();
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
