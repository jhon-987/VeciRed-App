package udh.edu.vecired.Controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import udh.edu.vecired.Database.AppDatabase;
import udh.edu.vecired.Models.CategoriasAdapter;
import udh.edu.vecired.Models.Publicacion;
import udh.edu.vecired.R;
import udh.edu.vecired.Views.PublicacionAdapter;

public class MainActivity extends AppCompatActivity {

    private static final int MENU_INICIAR_SESION = 1001;
    private RecyclerView rvPublicaciones;
    private PublicacionAdapter adapter;
    private Button btnCrearPublicacion;
    private AppDatabase database;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private EditText etBuscarPublicacion;
    private ImageButton btnFiltro;

    private String categoriaSeleccionada = "Todas las categorías";
    private String textoBusqueda = "";

    private UsuarioController usuarioController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        usuarioController = new UsuarioController(this);
        invalidateOptionsMenu();

        database = AppDatabase.getDatabase(this);

        etBuscarPublicacion = findViewById(R.id.etBuscarPublicacion);
        btnFiltro = findViewById(R.id.btnFiltro);

        rvPublicaciones = findViewById(R.id.rvPublicaciones);
        rvPublicaciones.setLayoutManager(new LinearLayoutManager(this));

        btnFiltro.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(MainActivity.this, btnFiltro);

            for (String categoria : CategoriasAdapter.obtenerCategoriasFiltro()) {
                popup.getMenu().add(categoria);
            }

            popup.setOnMenuItemClickListener(item -> {
                categoriaSeleccionada = item.getTitle().toString();

                filtrarPublicaciones();
                return true;
            });

            popup.show();
        });

        etBuscarPublicacion.addTextChangedListener(
                new android.text.TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s, int start, int count, int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s, int start, int before, int count) {

                        textoBusqueda = s.toString().trim();
                        filtrarPublicaciones();
                    }

                    @Override
                    public void afterTextChanged(android.text.Editable s) {
                    }
                }
        );

        btnCrearPublicacion = findViewById(R.id.btnCrearPublicacion);

        btnCrearPublicacion.setOnClickListener(v -> {
            Toast.makeText(
                    this, "Inicia sesión para continuar",
                    Toast.LENGTH_SHORT).show();
            if (usuarioController.obtenerUsuarioActual() == null) {
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
                return;
            }

            startActivity(new Intent(MainActivity.this, CrearPublicacionActivity.class));
        });
    }

    private void filtrarPublicaciones() {

        executor.execute(() -> {

            List<Publicacion> publicaciones =
                    database.publicacionDao().buscarPorTextoYCategoria(
                            textoBusqueda,
                            categoriaSeleccionada
                    );

            runOnUiThread(() -> {

                if (adapter == null) {
                    adapter = new PublicacionAdapter(
                            new ArrayList<>(publicaciones)
                    );

                    rvPublicaciones.setAdapter(adapter);

                } else {
                    adapter.actualizarLista(publicaciones);
                }
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        invalidateOptionsMenu();
        filtrarPublicaciones();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (usuarioController.obtenerUsuarioActual() != null) {
            getMenuInflater().inflate(R.menu.menu_principal, menu);
        } else {
            MenuItem item = menu.add(Menu.NONE, MENU_INICIAR_SESION, Menu.NONE, "Iniciar sesión");
            item.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == MENU_INICIAR_SESION) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            return true;
        }

        if (id == R.id.menu_inicio) {
            return true;
        }

        if (item.getItemId() == R.id.menu_mis_chats) {

            Intent intent = new Intent(
                    MainActivity.this,
                    MisChatsActivity.class
            );

            startActivity(intent);
            return true;
        }


        if (id == R.id.menu_mis_publicaciones) {
            Intent intent = new Intent(
                    MainActivity.this,
                    MisPublicacionesActivity.class
            );
            startActivity(intent);
            return true;
        }

        if (id == R.id.menu_mis_solicitudes) {
            Intent intent = new Intent(
                    MainActivity.this,
                    MisSolicitudesActivity.class
            );
            startActivity(intent);
            return true;
        }

        if (id == R.id.menu_solicitudes_recibidas) {
            Intent intent = new Intent(
                    MainActivity.this,
                    SolicitudesRecibidasActivity.class
            );
            startActivity(intent);
            return true;
        }

        if (id == R.id.menu_perfil) {
            Intent intent = new Intent(MainActivity.this, PerfilActivity.class);
            startActivity(intent);
            return true;
        }

        if (id == R.id.menu_cerrar_sesion) {
            usuarioController.cerrarSesion();
            invalidateOptionsMenu();
            Toast.makeText(this, "Cerrando sesión",
                    Toast.LENGTH_SHORT
            ).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
