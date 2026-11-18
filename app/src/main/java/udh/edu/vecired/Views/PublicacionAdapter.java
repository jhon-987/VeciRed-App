package udh.edu.vecired.Views;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import udh.edu.vecired.Controller.DetallePublicacionActivity;
import udh.edu.vecired.Models.Publicacion;
import udh.edu.vecired.R;

public class PublicacionAdapter extends RecyclerView.Adapter<PublicacionAdapter.PublicacionViewHolder> {

    private List<Publicacion> listaPublicaciones;
    public PublicacionAdapter(List<Publicacion> listaPublicaciones) {
        this.listaPublicaciones = listaPublicaciones;
    }

    public void actualizarLista(List<Publicacion> nuevasPublicaciones) {
        this.listaPublicaciones.clear();
        this.listaPublicaciones.addAll(nuevasPublicaciones);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PublicacionAdapter.PublicacionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_publicacion, parent, false);

        return new PublicacionViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull PublicacionAdapter.PublicacionViewHolder holder, int position) {

        Publicacion publicacion = listaPublicaciones.get(position);

        holder.tvTitulo.setText(publicacion.getTitulo());
        holder.tvCategoria.setText(publicacion.getCategoria());
        holder.tvDescripcion.setText(publicacion.getDescripcion());
        holder.tvBarrio.setText(publicacion.getBarrio());
        holder.tvPropietario.setText(publicacion.getPropietario());
        holder.tvEstado.setText(publicacion.getEstado());

        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();

            Intent intent = new Intent(context, DetallePublicacionActivity.class);

            intent.putExtra("titulo", publicacion.getTitulo());
            intent.putExtra("categoria", publicacion.getCategoria());
            intent.putExtra("descripcion", publicacion.getDescripcion());
            intent.putExtra("estado", publicacion.getEstado());
            intent.putExtra("barrio", publicacion.getBarrio());
            intent.putExtra("propietario", publicacion.getPropietario());
            intent.putExtra("idPublicacion", publicacion.getId());
            intent.putExtra("propietarioId", publicacion.getPropietarioId());

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return listaPublicaciones.size();
    }

    public static class PublicacionViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitulo, tvCategoria, tvDescripcion;
        TextView tvBarrio, tvPropietario, tvEstado;

        public PublicacionViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTitulo = itemView.findViewById(R.id.tvTituloPublicacion);
            tvCategoria = itemView.findViewById(R.id.tvCategoria);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcion);
            tvBarrio = itemView.findViewById(R.id.tvBarrio);
            tvPropietario = itemView.findViewById(R.id.tvPropietario);
            tvEstado = itemView.findViewById(R.id.tvEstado);
        }
    }
}
