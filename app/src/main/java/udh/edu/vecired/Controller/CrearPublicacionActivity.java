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

import udh.edu.vecired.Models.DatosPublicacion;
import udh.edu.vecired.Models.Publicacion;
import udh.edu.vecired.R;

public class CrearPublicacionActivity extends AppCompatActivity {

    private EditText etTitulo, etDescripcion, etBarrio;
    private Spinner spCategoria;
    private ImageView ivImagen;
    private Uri imagenSeleccionada;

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

        etTitulo = findViewById(R.id.etTituloPublicacion);
        etDescripcion = findViewById(R.id.etDescripcionPublicacion);
        etBarrio = findViewById(R.id.etBarrioPublicacion);
        spCategoria = findViewById(R.id.spCategoriaPublicacion);
        ivImagen = findViewById(R.id.ivImagenPublicacion);

        Button btnSeleccionarImagen = findViewById(R.id.btnSeleccionarImagen);
        Button btnPublicar = findViewById(R.id.btnPublicar);

        String[] categorias = {
                "Seleccionar categoría",
                "Herramientas",
                "Hogar",
                "Deportes",
                "Electrodomésticos",
                "Servicios",
                "Otros"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categorias
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spCategoria.setAdapter(adapter);

        selectorImagen = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                resultado -> {
                    if (resultado.getResultCode() == Activity.RESULT_OK
                            && resultado.getData() != null) {

                        imagenSeleccionada =
                                resultado.getData().getData();

                        ivImagen.setImageURI(imagenSeleccionada);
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
        String barrio = etBarrio.getText().toString().trim();
        String categoria = spCategoria.getSelectedItem().toString();

        if (titulo.isEmpty() || descripcion.isEmpty()
                || barrio.isEmpty()) {
            Toast.makeText(this,
                    "Completa todos los campos",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (spCategoria.getSelectedItemPosition() == 0) {
            Toast.makeText(this,
                    "Selecciona una categoría",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Publicacion nuevaPublicacion = new Publicacion(
                DatosPublicacion.obtenerNuevoId(),
                titulo,
                descripcion,
                categoria,
                "Disponnible",
                barrio,
                "Usuario"
        );

        DatosPublicacion.agregarPublicacion(nuevaPublicacion);



        Toast.makeText(this,
                "¡Publicación creada correctamente!",
                Toast.LENGTH_LONG).show();

        finish();
    }
}
