package com.trabajopractico.casatortas.ui.seguimiento;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.trabajopractico.casatortas.R;

import java.util.List;

// Línea de tiempo del seguimiento: un ítem por paso (Pagada → En preparación → Listo → Retirado)
public class PasoSeguimientoAdapter extends RecyclerView.Adapter<PasoSeguimientoAdapter.ViewHolderPaso> {

    private final List<ItemPaso> listaPasos;
    private final LayoutInflater inflater;

    public PasoSeguimientoAdapter(List<ItemPaso> pasos, LayoutInflater inflater) {
        this.listaPasos = pasos;
        this.inflater = inflater;
    }

    @NonNull
    @Override
    public ViewHolderPaso onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = inflater.inflate(R.layout.item_paso_seguimiento, parent, false);
        return new ViewHolderPaso(itemView);
    }

    // Carga en el ítem los valores que ya armó el ViewModel
    @Override
    public void onBindViewHolder(@NonNull ViewHolderPaso holder, int position) {
        ItemPaso paso = listaPasos.get(position);
        holder.circulo.setBackgroundResource(paso.fondoCirculoRes);
        holder.circulo.setText(paso.textoCirculo);
        holder.titulo.setText(paso.titulo);
        holder.titulo.setTextColor(paso.colorTitulo);
        holder.titulo.setTypeface(null, paso.estiloTitulo);
        holder.detalle.setText(paso.detalle);
        holder.detalle.setVisibility(paso.visibilidadDetalle);
        holder.linea.setBackgroundColor(paso.colorLinea);
        holder.linea.setVisibility(paso.visibilidadLinea);
    }

    @Override
    public int getItemCount() {
        return listaPasos != null ? listaPasos.size() : 0;
    }

    public static class ViewHolderPaso extends RecyclerView.ViewHolder {
        TextView circulo, titulo, detalle;
        View linea;

        public ViewHolderPaso(@NonNull View itemView) {
            super(itemView);
            circulo = itemView.findViewById(R.id.tvCirculoPaso);
            titulo = itemView.findViewById(R.id.tvTituloPaso);
            detalle = itemView.findViewById(R.id.tvDetallePaso);
            linea = itemView.findViewById(R.id.vLineaPaso);
        }
    }
}
