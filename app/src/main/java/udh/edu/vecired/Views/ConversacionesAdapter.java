package udh.edu.vecired.Views;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import udh.edu.vecired.Models.Conversacion;
import udh.edu.vecired.R;

public class ConversacionesAdapter extends RecyclerView.Adapter<ConversacionesAdapter.ViewHolder> {

    private List<Conversacion> listaConversaciones;
    private OnConversacionClickListener listener;

    public interface OnConversacionClickListener {
        void onClick(Conversacion conversacion);
    }

    public ConversacionesAdapter(
            List<Conversacion> listaConversaciones,
            OnConversacionClickListener listener) {

        this.listaConversaciones = listaConversaciones;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_conversacion, parent, false);

        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Conversacion conversacion = listaConversaciones.get(position);

        holder.txtNombre.setText(conversacion.getNombreUsuario());
        holder.txtUltimoMensaje.setText(conversacion.getUltimoMensaje());
        holder.txtFecha.setText(conversacion.getFecha());

        holder.itemView.setOnClickListener(v ->
                listener.onClick(conversacion));
    }

    @Override
    public int getItemCount() {
        return listaConversaciones.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtNombre, txtUltimoMensaje, txtFecha;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txtNombre = itemView.findViewById(R.id.txtNombreUsuario);
            txtUltimoMensaje = itemView.findViewById(R.id.txtUltimoMensaje);
            txtFecha = itemView.findViewById(R.id.txtFechaMensaje);
        }
    }
}