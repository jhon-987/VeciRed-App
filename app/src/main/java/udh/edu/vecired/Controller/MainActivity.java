package udh.edu.vecired.Controller;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;

import androidx.appcompat.widget.Toolbar;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import udh.edu.vecired.Models.DatosPublicacion;
import udh.edu.vecired.R;
import udh.edu.vecired.Views.PublicacionAdapter;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvPublicaciones;
    private PublicacionAdapter adapter;

    private Button btnCrearPublicacion;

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

        rvPublicaciones = findViewById(R.id.rvPublicaciones);

        rvPublicaciones.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new PublicacionAdapter(
                DatosPublicacion.obtenerPublicaciones()
        );

        rvPublicaciones.setAdapter(adapter);

        Button btnCrearPublicacion = findViewById(R.id.btnCrearPublicacion);

        btnCrearPublicacion.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    CrearPublicacionActivity.class
            );
            startActivity(intent);
        });
    }


    @Override
    protected void onResume() {
        super.onResume();

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_principal, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.menu_inicio) {
            return true;
        }

        if (id == R.id.menu_perfil) {
            Intent intent = new Intent(MainActivity.this, PerfilActivity.class);
            startActivity(intent);
            return true;
        }

        if (id == R.id.menu_cerrar_sesion) {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }


}