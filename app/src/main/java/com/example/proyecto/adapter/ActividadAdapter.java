package com.example.proyecto.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.proyecto.R;
import com.example.proyecto.model.Actividad;

import java.util.ArrayList;

/**
 * Adaptador para mostrar una lista de actividades de voluntariado en un {@link RecyclerView}.
 */
public class ActividadAdapter extends RecyclerView.Adapter<ActividadAdapter.ActividadViewHolder> {

    /**
     * Interfaz para gestionar los eventos de clic sobre los elementos de la lista de actividades.
     */
    public interface OnActividadClickListener {
        /**
         * Se invoca cuando el usuario hace clic sobre una actividad.
         *
         * @param actividad la actividad seleccionada
         */
        void onActividadClick(Actividad actividad);
    }

    private final ArrayList<Actividad> actividades;
    private final OnActividadClickListener listener;

    /**
     * Crea una nueva instancia del adaptador de actividades.
     *
     * @param actividades la lista de actividades a mostrar
     * @param listener el escuchador de eventos para los clics en cada actividad
     */
    public ActividadAdapter(ArrayList<Actividad> actividades, OnActividadClickListener listener) {
        this.actividades = actividades;
        this.listener = listener;
    }

    /**
     * Infla el diseño XML de cada elemento e inicializa el ViewHolder.
     *
     * @param parent la vista padre en la que se añadirá la nueva vista
     * @param viewType el tipo de vista del nuevo elemento
     * @return una nueva instancia de {@link ActividadViewHolder}
     */
    @NonNull
    @Override
    public ActividadViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_actividad, parent, false);
        return new ActividadViewHolder(vista);
    }

    /**
     * Vincula los datos de una actividad específica con las vistas del ViewHolder en la posición dada.
     *
     * @param holder el ViewHolder que debe ser actualizado
     * @param position la posición del elemento dentro de la lista
     */
    @Override
    public void onBindViewHolder(@NonNull ActividadViewHolder holder, int position) {
        Actividad actividad = actividades.get(position);
        Context context = holder.itemView.getContext();
        holder.tvNombre.setText(actividad.getNombre());
        holder.tvFecha.setText(context.getString(R.string.detalle_fecha, actividad.getFecha()));
        holder.tvLugar.setText(context.getString(R.string.detalle_lugar, actividad.getLugar()));
        holder.tvCupos.setText(context.getString(R.string.item_cupos, actividad.getCupos()));
        holder.itemView.setOnClickListener(v -> listener.onActividadClick(actividad));
    }

    /**
     * Devuelve el número total de elementos en la lista de actividades.
     *
     * @return la cantidad total de actividades
     */
    @Override
    public int getItemCount() {
        return actividades.size();
    }

    /**
     * ViewHolder que mantiene las referencias de las vistas correspondientes a un elemento de la lista de actividades.
     */
    static class ActividadViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombre;
        TextView tvFecha;
        TextView tvLugar;
        TextView tvCupos;

        /**
         * Constructor del ViewHolder que vincula las vistas internas mediante sus identificadores.
         *
         * @param itemView la vista raíz del elemento
         */
        ActividadViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreItem);
            tvFecha = itemView.findViewById(R.id.tvFechaItem);
            tvLugar = itemView.findViewById(R.id.tvLugarItem);
            tvCupos = itemView.findViewById(R.id.tvCuposItem);
        }
    }
}