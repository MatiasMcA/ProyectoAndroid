package com.example.proyecto.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyecto.R;
import com.example.proyecto.model.Inscripcion;

import java.util.ArrayList;

/**
 * Adaptador para mostrar la lista de inscripciones a actividades en un {@link RecyclerView}.
 */
public class InscripcionAdapter extends RecyclerView.Adapter<InscripcionAdapter.InscripcionViewHolder> {

    /**
     * Interfaz para gestionar los eventos de clic sobre los elementos de la lista de inscripciones.
     */
    public interface OnInscripcionClickListener {
        /**
         * Se invoca cuando el usuario hace clic sobre una inscripción.
         *
         * @param inscripcion la inscripción seleccionada
         */
        void onInscripcionClick(Inscripcion inscripcion);
    }

    private final ArrayList<Inscripcion> inscripciones;
    private final OnInscripcionClickListener listener;

    /**
     * Crea una nueva instancia del adaptador de inscripciones.
     *
     * @param inscripciones la lista de inscripciones a mostrar
     * @param listener el escuchador de eventos para los clics en cada inscripción (puede ser null)
     */
    public InscripcionAdapter(ArrayList<Inscripcion> inscripciones, OnInscripcionClickListener listener) {
        this.inscripciones = inscripciones;
        this.listener = listener;
    }

    /**
     * Infla el diseño XML de cada elemento de inscripción e inicializa el ViewHolder.
     *
     * @param parent la vista padre en la que se añadirá la nueva vista
     * @param viewType el tipo de vista del nuevo elemento
     * @return una nueva instancia de {@link InscripcionViewHolder}
     */
    @NonNull
    @Override
    public InscripcionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_inscripcion, parent, false);
        return new InscripcionViewHolder(vista);
    }

    /**
     * Vincula los datos de una inscripción con las vistas del ViewHolder en la posición dada.
     *
     * @param holder el ViewHolder que debe ser actualizado
     * @param position la posición del elemento dentro de la lista
     */
    @Override
    public void onBindViewHolder(@NonNull InscripcionViewHolder holder, int position) {
        Inscripcion inscripcion = inscripciones.get(position);
        Context context = holder.itemView.getContext();
        holder.tvNombre.setText(inscripcion.getNombre());
        holder.tvFechaLugar.setText(context.getString(R.string.item_fecha_lugar,
                inscripcion.getFecha(), inscripcion.getLugar()));
        holder.tvHoras.setText(context.getString(R.string.item_horas, inscripcion.getHoras()));
        if (listener != null) {
            holder.itemView.setOnClickListener(v -> listener.onInscripcionClick(inscripcion));
        } else {
            holder.itemView.setOnClickListener(null);
            holder.itemView.setClickable(false);
        }
    }

    /**
     * Devuelve el número total de elementos en la lista de inscripciones.
     *
     * @return la cantidad total de inscripciones
     */
    @Override
    public int getItemCount() {
        return inscripciones.size();
    }

    /**
     * ViewHolder que mantiene las referencias de las vistas correspondientes a un elemento de inscripción.
     */
    static class InscripcionViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombre;
        TextView tvFechaLugar;
        TextView tvHoras;

        /**
         * Constructor del ViewHolder que vincula las vistas internas mediante sus identificadores.
         *
         * @param itemView la vista raíz del elemento de inscripción
         */
        InscripcionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreInscripcion);
            tvFechaLugar = itemView.findViewById(R.id.tvFechaLugarInscripcion);
            tvHoras = itemView.findViewById(R.id.tvHorasInscripcion);
        }
    }
}