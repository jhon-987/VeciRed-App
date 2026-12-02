package udh.edu.vecired.Controller;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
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

    private TextView tvTitulo, tvCategoria, tvDescripcion, tvEstado, tvUbicacion, tvPropietario;
    private ImageView ivDetalleImagen;
    private Button btnVolver, btnEditar, btnEliminar, btnSolicitar, btnAbrirChat;
    private UsuarioController usuarioController;
    private AppDatabase database;
    private int idPublicacion;
    private int propietarioId;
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
        tvUbicacion = findViewById(R.id.tvDetalleUbicacion);
        tvPropietario = findViewById(R.id.tvDetallePropietario);
        ivDetalleImagen = findViewById(R.id.ivDetalleImagen);
        btnVolver = findViewById(R.id.btnVolver);
        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnSolicitar = findViewById(R.id.btnSolicitar);
        btnAbrirChat = findViewById(R.id.btnAbrirChat);

        usuarioController = new UsuarioController(this);
        database = AppDatabase.getDatabase(this);

        idPublicacion = getIntent().getIntExtra("idPublicacion", -1);
        propietarioId = getIntent().getIntExtra("propietarioId", -1);

        btnEditar.setVisibility(View.GONE);
        btnEliminar.setVisibility(View.GONE);
        btnSolicitar.setVisibility(View.GONE);
        btnAbrirChat.setVisibility(View.GONE);

        btnVolver.setOnClickListener(v -> finish());

        btnSolicitar.setOnClickListener(v -> {
            Usuario usuarioActual = usuarioController.obtenerUsuarioActual();

            if (usuarioActual == null) {
                Toast.makeText(
                        this, "Inicia sesión para continuar",
                        Toast.LENGTH_SHORT).show();
                startActivity(new Intent(
                        DetallePublicacionActivity.this,
                        LoginActivity.class
                ));
                return;
            }

            if (usuarioActual.getId() == propietarioId) {
                Toast.makeText(this, R.string.error_solicitud_propia, Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(
                    DetallePublicacionActivity.this,
                    EnviarSolicitudActivity.class
            );

            intent.putExtra("publicacionId", idPublicacion);
            intent.putExtra("propietarioId", propietarioId);

            startActivity(intent);
        });

        btnAbrirChat.setOnClickListener(v -> {
            Usuario usuarioActual = usuarioController.obtenerUsuarioActual();

            if (usuarioActual == null) {
                Toast.makeText(
                        this, "Inicia sesión para continuar",
                        Toast.LENGTH_SHORT).show();
                startActivity(new Intent(
                        DetallePublicacionActivity.this,
                        LoginActivity.class
                ));
                return;
            }

            if (usuarioActual.getId() == propietarioId) {
                return;
            }

            Intent intent = new Intent(
                    DetallePublicacionActivity.this,
                    ChatActivity.class
            );

            intent.putExtra("receptorId", propietarioId);
            intent.putExtra("nombreUsuario", getIntent().getStringExtra("propietario"));

            startActivity(intent);
        });

        btnEliminar.setOnClickListener(v -> {
            Usuario usuarioActual = usuarioController.obtenerUsuarioActual();
            if (usuarioActual != null && usuarioActual.getId() == propietarioId) {
                eliminarPublicacion();
            }
        });

        btnEditar.setOnClickListener(v -> {
            Usuario usuarioActual = usuarioController.obtenerUsuarioActual();

            if (usuarioActual != null && usuarioActual.getId() == propietarioId) {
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

    private void cargarDetalle() {
        if (idPublicacion <= 0) {
            finish();
            return;
        }

        executor.execute(() -> {
            Publicacion publicacion = database.publicacionDao().buscarPorId(idPublicacion);

            runOnUiThread(() -> {
                if (publicacion == null) {
                    Toast.makeText(this, R.string.error_publicacion_no_encontrada,
                            Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                propietarioId = publicacion.getPropietarioId();

                String imagenUri = publicacion.getImagenUri();

                if (imagenUri != null && !imagenUri.isEmpty()) {
                    ivDetalleImagen.setVisibility(View.VISIBLE);
                    ivDetalleImagen.setImageURI(Uri.parse(imagenUri));
                } else {
                    ivDetalleImagen.setVisibility(View.GONE);
                }

                Usuario usuarioActual = usuarioController.obtenerUsuarioActual();

                boolean esPropietario = usuarioActual != null
                        && usuarioActual.getId() == propietarioId;

                btnEditar.setVisibility(esPropietario ? View.VISIBLE : View.GONE);
                btnEliminar.setVisibility(esPropietario ? View.VISIBLE : View.GONE);

                btnAbrirChat.setVisibility(esPropietario ? View.GONE : View.VISIBLE);

                boolean disponible = "Disponible".equals(publicacion.getEstado());

                btnSolicitar.setVisibility(
                        !esPropietario && disponible ? View.VISIBLE : View.GONE
                );

                tvTitulo.setText(publicacion.getTitulo());

                tvCategoria.setText(getString(
                        R.string.detalle_categoria, publicacion.getCategoria()
                ));

                tvDescripcion.setText(getString(
                        R.string.detalle_descripcion, publicacion.getDescripcion()
                ));

                tvEstado.setText(getString(
                        R.string.detalle_estado, publicacion.getEstado()
                ));

                tvUbicacion.setText(getString(
                        R.string.detalle_ubicacion, publicacion.getUbicacion()
                ));

                tvPropietario.setText(getString(
                        R.string.detalle_propietario, publicacion.getPropietario()
                ));
            });
        });
    }

    private void eliminarPublicacion() {

        new AlertDialog.Builder(this)
                .setTitle(R.string.titulo_confirmar_eliminacion)
                .setMessage(R.string.mensaje_confirmar_eliminacion)
                .setPositiveButton(R.string.confirmar_eliminar,
                        (dialog, which) -> {

                            executor.execute(() -> {
                                Publicacion publicacion = database.publicacionDao()
                                        .buscarPorId(idPublicacion);
                                if (publicacion == null) {
                                    runOnUiThread(() -> {
                                        Toast.makeText(this,
                                                R.string.error_publicacion_no_encontrada,
                                                Toast.LENGTH_SHORT).show();
                                        finish();
                                    });
                                    return;
                                }

                                Usuario usuarioActual = usuarioController.obtenerUsuarioActual();

                                if (usuarioActual == null
                                        || publicacion.getPropietarioId() != usuarioActual.getId()) {

                                    runOnUiThread(() -> {
                                        Toast.makeText(this, R.string.error_permiso_edicion,
                                                Toast.LENGTH_SHORT).show();
                                        finish();
                                    });
                                    return;
                                }

                                database.publicacionDao().eliminar(publicacion);

                                runOnUiThread(() -> {
                                    Toast.makeText(this,
                                            R.string.mensaje_publicacion_eliminada,
                                            Toast.LENGTH_SHORT).show();
                                    finish();
                                });
                            });
                        })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}