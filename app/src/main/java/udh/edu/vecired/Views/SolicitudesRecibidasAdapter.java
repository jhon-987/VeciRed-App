package udh.edu.vecired.Views;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import udh.edu.vecired.Controller.RegistrarValoracionActivity;
import udh.edu.vecired.Controller.SolicitudController;
import udh.edu.vecired.Models.Solicitud;
import udh.edu.vecired.Models.Usuario;
import udh.edu.vecired.R;

public class SolicitudesRecibidasAdapter extends RecyclerView.Adapter<SolicitudesRecibidasAdapter.SolicitudViewHolder> {

    private final List<Solicitud> listaSolicitudes;
    private final List<Usuario> listaUsuarios;
    private final SolicitudController solicitudController;
    private final int usuarioActualId;

    public SolicitudesRecibidasAdapter(
            List<Solicitud> listaSolicitudes,
            List<Usuario> listaUsuarios,
            SolicitudController solicitudController,
            int usuarioActualId) {

        this.listaSolicitudes = listaSolicitudes;
        this.listaUsuarios = listaUsuarios;
        this.solicitudController = solicitudController;
        this.usuarioActualId = usuarioActualId;
    }

    @NonNull
    @Override
    public SolicitudViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_solicitud_recibida, parent, false);
        return new SolicitudViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull SolicitudViewHolder holder, int position) {
        Solicitud solicitud = listaSolicitudes.get(position);
        Usuario usuario = position < listaUsuarios.size()
                ? listaUsuarios.get(position)
                : null;

        if (usuario != null) {
            holder.tvSolicitante.setText("Solicitante: " + usuario.getNombre());
        } else {
            holder.tvSolicitante.setText("Solicitante desconocido");
        }

        holder.tvTipo.setText(solicitud.getTipoSolicitud());
        holder.tvMensaje.setText("Mensaje: " + solicitud.getMensaje());
        holder.tvFecha.setText("Fecha: " + solicitud.getFechaSolicitud());
        holder.tvEstado.setText("Estado: " + solicitud.getEstado());

        boolean pendiente = "PENDIENTE".equals(solicitud.getEstado());
        boolean aceptada = "ACEPTADA".equals(solicitud.getEstado());
        boolean completada = "COMPLETADA".equals(solicitud.getEstado());

        holder.layoutFinalizarSolicitud.setVisibility(
                aceptada ? View.VISIBLE : View.GONE
        );

        holder.layoutAcciones.setVisibility(
                pendiente ? View.VISIBLE : View.GONE
        );

        holder.btnFinalizarSolicitud.setOnClickListener(v -> {
            finalizarSolicitud(holder, solicitud);
        });

        holder.btnAceptar.setOnClickListener(v -> {
            actualizarEstado(holder, solicitud, true);
        });

        holder.layoutCalificarSolicitante.setVisibility(
                completada ? View.VISIBLE : View.GONE
        );

        holder.btnCalificarSolicitante.setOnClickListener(v -> {

            android.content.Intent intent =
                    new android.content.Intent(
                            holder.itemView.getContext(),
                            RegistrarValoracionActivity.class
                    );

            intent.putExtra("solicitudId", solicitud.getId());
            intent.putExtra("usuarioValoradorId", usuarioActualId);
            intent.putExtra("usuarioValoradoId", solicitud.getSolicitanteId());

            holder.itemView.getContext().startActivity(intent);
        });

        holder.btnRechazar.setOnClickListener(v -> {
            actualizarEstado(holder, solicitud, false);
        });
    }

    private void actualizarEstado(
            SolicitudViewHolder holder,
            Solicitud solicitud,
            boolean aceptar) {

        holder.btnAceptar.setEnabled(false);
        holder.btnRechazar.setEnabled(false);

        if (aceptar) {
            solicitudController.aceptarSolicitud(
                    solicitud.getId(), usuarioActualId,
                    resultado -> {
                        if (resultado) {
                            solicitud.setEstado("ACEPTADA");
                            for (int i = 0; i < listaSolicitudes.size(); i++) {
                                Solicitud otra = listaSolicitudes.get(i);

                                if (otra.getPublicacionId() == solicitud.getPublicacionId()
                                        && otra.getId() != solicitud.getId()
                                        && "PENDIENTE".equals(otra.getEstado())) {

                                    otra.setEstado("RECHAZADA");
                                }
                            }
                            Toast.makeText(holder.itemView.getContext(), "Solicitud aceptada",
                                    Toast.LENGTH_SHORT).show();
                            notifyDataSetChanged();
                        }
                        else {
                            Toast.makeText(
                                    holder.itemView.getContext(),
                                    "No se pudo aceptar la solicitud",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }

                        holder.btnAceptar.setEnabled(true);
                        holder.btnRechazar.setEnabled(true);
                    }
            );
        } else {
            solicitudController.rechazarSolicitud(
                    solicitud.getId(), usuarioActualId,
                    resultado -> {
                        if (resultado) {
                            solicitud.setEstado("RECHAZADA");
                            Toast.makeText(
                                    holder.itemView.getContext(),
                                    "Solicitud rechazada",
                                    Toast.LENGTH_SHORT
                            ).show();
                            notifyDataSetChanged();
                        } else {
                            Toast.makeText(
                                    holder.itemView.getContext(),
                                    "No se pudo rechazar la solicitud",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }

                        holder.btnAceptar.setEnabled(true);
                        holder.btnRechazar.setEnabled(true);
                    }
            );
        }
    }

    private void finalizarSolicitud( SolicitudViewHolder holder, Solicitud solicitud) {

        holder.btnFinalizarSolicitud.setEnabled(false);

        solicitudController.completarSolicitud(
                solicitud.getId(), usuarioActualId,
                resultado -> {

                    if (resultado) {
                        solicitud.setEstado("COMPLETADA");

                        Toast.makeText(
                                holder.itemView.getContext(),
                                "Solicitud finalizada correctamente",
                                Toast.LENGTH_SHORT
                        ).show();

                        int posicion = holder.getAdapterPosition();

                        if (posicion != RecyclerView.NO_POSITION) {
                            notifyItemChanged(posicion);
                        }

                    } else {
                        Toast.makeText(
                                holder.itemView.getContext(),
                                "No se pudo finalizar la solicitud",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    holder.btnFinalizarSolicitud.setEnabled(true);
                }
        );
    }

    @Override
    public int getItemCount() {
        return listaSolicitudes.size();
    }

    static class SolicitudViewHolder extends RecyclerView.ViewHolder {
        TextView tvTipo, tvSolicitante, tvMensaje, tvFecha, tvEstado;
        LinearLayout layoutAcciones, layoutFinalizarSolicitud, layoutCalificarSolicitante;
        Button btnAceptar, btnRechazar, btnFinalizarSolicitud, btnCalificarSolicitante;

        public SolicitudViewHolder (@NonNull View itemView) {
            super(itemView);

            tvTipo = itemView.findViewById(R.id.tvTipoSolicitud);
            tvSolicitante = itemView.findViewById(R.id.tvSolicitante);
            tvMensaje = itemView.findViewById(R.id.tvMensajeSolicitud);
            tvFecha = itemView.findViewById(R.id.tvFechaSolicitud);
            tvEstado = itemView.findViewById(R.id.tvEstadoSolicitud);

            layoutAcciones = itemView.findViewById(R.id.layoutAccionesSolicitud);
            btnAceptar = itemView.findViewById(R.id.btnAceptarSolicitud);
            btnRechazar = itemView.findViewById(R.id.btnRechazarSolicitud);

            layoutFinalizarSolicitud = itemView.findViewById(R.id.layoutFinalizarSolicitud);
            btnFinalizarSolicitud = itemView.findViewById(R.id.btnFinalizarSolicitud);

            layoutCalificarSolicitante = itemView.findViewById(R.id.layoutCalificarSolicitante);

            btnCalificarSolicitante = itemView.findViewById(R.id.btnCalificarSolicitante);
        }
    }
}
