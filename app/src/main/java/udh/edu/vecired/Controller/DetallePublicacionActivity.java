package udh.edu.vecired.Controller;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import udh.edu.vecired.Database.AppDatabase;
import udh.edu.vecired.Models.Publicacion;
import udh.edu.vecired.Models.Usuario;
import udh.edu.vecired.R;

public class DetallePublicacionActivity extends AppCompatActivity {

    private TextView tvTitulo;
    private TextView tvCategoria, tvDescripcion, tvEstado, tvBarrio, tvPropietario;
    private Button btnVolver, btnEditar, btnEliminar, btnSolicitar, btnAbrirChat;
    private UsuarioController usuarioController;
    private int idPublicacion;
    private int propietarioId;

    private AppDatabase database;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle_publicacion);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvTitulo = findViewById(R.id.tvDetalleTitulo);
        tvCategoria = findViewById(R.id.tvDetalleCategoria);
        tvDescripcion = findViewById(R.id.tvDetalleDescripcion);
        tvEstado = findViewById(R.id.tvDetalleEstado);
        tvBarrio = findViewById(R.id.tvDetalleBarrio);
        tvPropietario = findViewById(R.id.tvDetallePropietario);
        btnVolver = findViewById(R.id.btnVolver);
        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnSolicitar = findViewById(R.id.btnSolicitar);
        btnAbrirChat = findViewById(R.id.btnAbrirChat);

        usuarioController = new UsuarioController(this);
        database = AppDatabase.getDatabase(this);

        idPublicacion = getIntent().getIntExtra("idPublicacion", -1);
        propietarioId = getIntent().getIntExtra("propietarioId", -1);

        Usuario usuario = usuarioController.obtenerUsuarioActual();
        if (usuario != null && usuario.getId() == propietarioId) {
            btnEditar.setVisibility(View.VISIBLE);
            btnEliminar.setVisibility(View.VISIBLE);
            btnSolicitar.setVisibility(View.GONE);
            btnAbrirChat.setVisibility(View.GONE);
        } else {
            btnEditar.setVisibility(View.GONE);
            btnEliminar.setVisibility(View.GONE);
            btnSolicitar.setVisibility(View.VISIBLE);
            btnAbrirChat.setVisibility(View.VISIBLE);
        }

        String titulo = getIntent().getStringExtra("titulo");
        String categoria = getIntent().getStringExtra("categoria");
        String descripcion = getIntent().getStringExtra("descripcion");
        String estado = getIntent().getStringExtra("estado");
        String barrio = getIntent().getStringExtra("barrio");
        String propietario = getIntent().getStringExtra("propietario");

        tvTitulo.setText(titulo);
        tvCategoria.setText("Categoría: " + categoria);
        tvDescripcion.setText("Descripción: " + descripcion);
        tvEstado.setText("Estado: " + estado);
        tvBarrio.setText("Barrio: " + barrio);
        tvPropietario.setText("Propietario: " + propietario);

        btnVolver.setOnClickListener(v -> finish());

        btnSolicitar.setOnClickListener(v -> {
            Usuario usuarioAtual = usuarioController.obtenerUsuarioActual();
            if (usuarioAtual == null) {
                Toast.makeText(this, "Debes inciar sesion para solicitar", Toast.LENGTH_SHORT).show();
                return;
            }
            if (usuarioAtual.getId() == propietarioId) {
                Toast.makeText(this, "No puedes solicitar tu propia publicacion", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(DetallePublicacionActivity.this, EnviarSolicitudActivity.class);

            intent.putExtra("publicacionId", idPublicacion);
            intent.putExtra("propietarioId", propietarioId);

            startActivity(intent);
        });

        btnAbrirChat.setOnClickListener(v -> {

            Usuario usuarioActual = usuarioController.obtenerUsuarioActual();

            if (usuarioActual == null) {
                Toast.makeText(this,
                        "Debes iniciar sesión para enviar mensajes",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(DetallePublicacionActivity.this,
                    ChatActivity.class);

            intent.putExtra("receptorId", propietarioId);
            intent.putExtra("nombreUsuario", getIntent().getStringExtra("propietario"));

            startActivity(intent);
        });

        btnEliminar.setOnClickListener(v -> {
            if (propietarioId == usuarioController.obtenerUsuarioActual().getId()) {
                eliminarPublicacion();
            }
        });

        btnEditar.setOnClickListener(v -> {

            Usuario usuarioActual =
                    usuarioController.obtenerUsuarioActual();

            if (usuarioActual != null &&
                    usuarioActual.getId() == propietarioId) {

                Intent intent = new Intent(
                        DetallePublicacionActivity.this,
                        EditarPublicacionActivity.class
                );

                intent.putExtra("idPublicacion", idPublicacion);

                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarDetalle();
    }

    public void cargarDetalle() {
        executor.execute(() -> {
            Publicacion publicacion = database.publicacionDao().buscarPorId(idPublicacion);

            runOnUiThread(() -> {
                if (publicacion == null) {
                    finish();
                    return;
                }

                tvTitulo.setText(publicacion.getTitulo());
                tvCategoria.setText("Categoría: " + publicacion.getCategoria());
                tvDescripcion.setText("Descripción: " + publicacion.getDescripcion());
                tvEstado.setText("Estado: " + publicacion.getEstado());
                tvBarrio.setText("Barrio: " + publicacion.getBarrio());
                tvPropietario.setText("Propietario: " + publicacion.getPropietario());
            });
        });
    }

    private void eliminarPublicacion() {
        new AlertDialog.Builder(this).setTitle("Eliminar publicacion")
                .setMessage("¿Estás seguro de que deseas eliminar esta publicación?")
                .setPositiveButton("Si, eliminar", (dialog, which) -> {
                    executor.execute(() -> {
                        database.publicacionDao().eliminar(database.publicacionDao().buscarPorId(idPublicacion));

                        runOnUiThread(() -> {
                            Toast.makeText(this,
                                    "Publicacion eliminada",
                                    Toast.LENGTH_SHORT).show();

                            finish();
                        });
                    });
                }).setNegativeButton("Cancelar", null).show();
    }
}