
package udh.edu.vecired.Views;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

import udh.edu.vecired.Models.Valoracion;
import udh.edu.vecired.R;

public class ValoracionesAdapter extends RecyclerView.Adapter<ValoracionesAdapter.ValoracionViewHolder> {

    private final List<Valoracion> listaValoraciones;

    public ValoracionesAdapter(List<Valoracion> listaValoraciones) {
        this.listaValoraciones = listaValoraciones;
    }

    @NonNull
    @Override
    public ValoracionViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_valoracion, parent, false);

        return new ValoracionViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ValoracionViewHolder holder, int position) {

        Valoracion valoracion = listaValoraciones.get(position);

        holder.tvCalificacion.setText(
                String.format(Locale.getDefault(),
                        "%d / 5 ★", valoracion.getCalificacion())
        );

        String comentario = valoracion.getComentario();

        if (comentario == null || comentario.trim().isEmpty()) {
            holder.tvComentario.setText(
                    R.string.valoracion_sin_comentario
            );
        } else {
            holder.tvComentario.setText(comentario);
        }

        holder.tvFecha.setText(valoracion.getFechaValoracion());
    }

    @Override
    public int getItemCount() {
        return listaValoraciones.size();
    }

    static class ValoracionViewHolder extends RecyclerView.ViewHolder {

        TextView tvCalificacion, tvComentario, tvFecha;

        public ValoracionViewHolder(@NonNull View itemView) {
            super(itemView);

            tvCalificacion = itemView.findViewById(R.id.tvCalificacionItem);
            tvComentario = itemView.findViewById(R.id.tvComentarioItem);
            tvFecha = itemView.findViewById(R.id.tvFechaValoracionItem);
        }
    }
}
