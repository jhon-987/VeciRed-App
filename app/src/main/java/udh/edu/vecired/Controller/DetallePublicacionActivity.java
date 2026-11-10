package udh.edu.vecired.Controller;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import udh.edu.vecired.R;

public class DetallePublicacionActivity extends AppCompatActivity {

    private TextView tvTitulo;
    TextView tvCategoria, tvDescripcion, tvEstado, tvBarrio, tvPropietario;
    Button btnVolver;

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
    }
}