
package udh.edu.vecired.Views;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import udh.edu.vecired.Models.Publicacion;
import udh.edu.vecired.Models.Solicitud;
import udh.edu.vecired.R;

public class MisSolicitudesAdapter extends RecyclerView.Adapter<MisSolicitudesAdapter.SolicitudViewHolder> {

    private final List<Solicitud> listaSolicitudes;
    private final List<Publicacion> listaPublicaciones;

    public MisSolicitudesAdapter(
            List<Solicitud> listaSolicitudes,
            List<Publicacion> listaPublicaciones) {

        this.listaSolicitudes = listaSolicitudes;
        this.listaPublicaciones = listaPublicaciones;
    }

    @NonNull
    @Override
    public SolicitudViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_mi_solicitud, parent, false);

        return new SolicitudViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(
            @NonNull SolicitudViewHolder holder, int position) {

        Solicitud solicitud = listaSolicitudes.get(position);
        Publicacion publicacion = listaPublicaciones.get(position);

        if (publicacion != null) {
            holder.tvPublicacion.setText(
                    "Publicación: " + publicacion.getTitulo());
        } else {
            holder.tvPublicacion.setText(
                    "Publicación no disponible");
        }

        holder.tvTipo.setText(
                "Tipo: " + solicitud.getTipoSolicitud());

        holder.tvMensaje.setText(
                "Mensaje: " + solicitud.getMensaje());

        holder.tvFecha.setText(
                "Fecha: " + solicitud.getFechaSolicitud());

        holder.tvEstado.setText(
                "Estado: " + solicitud.getEstado());

        if ("ACEPTADA".equals(solicitud.getEstado())) {
            holder.tvEstado.setTextColor(
                    android.graphics.Color.rgb(25, 135, 84));
        } else if ("RECHAZADA".equals(solicitud.getEstado())) {
            holder.tvEstado.setTextColor(
                    android.graphics.Color.rgb(220, 53, 69));
        } else {
            holder.tvEstado.setTextColor(
                    android.graphics.Color.rgb(255, 152, 0));
        }
    }

    @Override
    public int getItemCount() {
        return listaSolicitudes.size();
    }

    static class SolicitudViewHolder extends RecyclerView.ViewHolder {

        TextView tvPublicacion;
        TextView tvTipo;
        TextView tvMensaje;
        TextView tvFecha;
        TextView tvEstado;

        public SolicitudViewHolder(@NonNull View itemView) {
            super(itemView);

            tvPublicacion = itemView.findViewById(R.id.tvPublicacionSolicitud);
            tvTipo = itemView.findViewById(R.id.tvTipoMiSolicitud);
            tvMensaje = itemView.findViewById(R.id.tvMensajeMiSolicitud);
            tvFecha = itemView.findViewById(R.id.tvFechaMiSolicitud);
            tvEstado = itemView.findViewById(R.id.tvEstadoMiSolicitud);
        }
    }
}
