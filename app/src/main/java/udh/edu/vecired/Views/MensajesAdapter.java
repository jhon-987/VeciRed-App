package udh.edu.vecired.Views;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import udh.edu.vecired.Models.Mensaje;
import udh.edu.vecired.R;

public class MensajesAdapter extends RecyclerView.Adapter<MensajesAdapter.MensajeViewHolder> {

    private List<Mensaje> listaMensajes;
    private int usuarioActualId;

    public MensajesAdapter(List<Mensaje> listaMensajes, int usuarioActualId) {
        this.listaMensajes = listaMensajes;
        this.usuarioActualId = usuarioActualId;
    }

    @NonNull
    @Override
    public MensajeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_mensaje, parent, false);

        return new MensajeViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull MensajeViewHolder holder, int position) {

        Mensaje mensaje = listaMensajes.get(position);

        holder.txtContenido.setText(mensaje.getContenido());
        holder.txtFecha.setText(mensaje.getFecha());

        LinearLayout.LayoutParams parametros =
                (LinearLayout.LayoutParams) holder.contenedor.getLayoutParams();

        if (mensaje.getEmisorId() == usuarioActualId) {
            parametros.gravity = android.view.Gravity.END;
            holder.contenedor.setBackgroundColor(Color.parseColor("#C8E6C9"));
        } else {
            parametros.gravity = android.view.Gravity.START;
            holder.contenedor.setBackgroundColor(Color.parseColor("#EEEEEE"));
        }

        holder.contenedor.setLayoutParams(parametros);
    }

    @Override
    public int getItemCount() {
        return listaMensajes.size();
    }

    public static class MensajeViewHolder extends RecyclerView.ViewHolder {

        LinearLayout contenedor;
        TextView txtContenido, txtFecha;

        public MensajeViewHolder(@NonNull View itemView) {
            super(itemView);

            contenedor = itemView.findViewById(R.id.contenedorMensaje);
            txtContenido = itemView.findViewById(R.id.txtContenidoMensaje);
            txtFecha = itemView.findViewById(R.id.txtFechaMensaje);
        }
    }
}