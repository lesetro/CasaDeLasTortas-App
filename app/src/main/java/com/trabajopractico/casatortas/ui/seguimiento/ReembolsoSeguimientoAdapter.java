package com.trabajopractico.casatortas.ui.seguimiento;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.trabajopractico.casatortas.R;

import java.util.List;

// Reembolsos del pedido: una tarjeta verde por cada uno, con el comprobante de la devolución
public class ReembolsoSeguimientoAdapter extends RecyclerView.Adapter<ReembolsoSeguimientoAdapter.ViewHolderReembolso> {

    private final List<ItemReembolso> listaReembolsos;
    private final LayoutInflater inflater;

    public ReembolsoSeguimientoAdapter(List<ItemReembolso> reembolsos, LayoutInflater inflater) {
        this.listaReembolsos = reembolsos;
        this.inflater = inflater;
    }

    @NonNull
    @Override
    public ViewHolderReembolso onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = inflater.inflate(R.layout.item_reembolso_seguimiento, parent, false);
        return new ViewHolderReembolso(itemView);
    }

    // Carga en la tarjeta los valores que ya armó el ViewModel
    @Override
    public void onBindViewHolder(@NonNull ViewHolderReembolso holder, int position) {
        ItemReembolso r = listaReembolsos.get(position);
        holder.titulo.setText(r.titulo);
        holder.monto.setText(r.monto);
        holder.numero.setText(r.numeroTransaccion);
        holder.numero.setVisibility(r.visibilidadNumero);
        holder.fecha.setText(r.fecha);
        holder.fecha.setVisibility(r.visibilidadFecha);
        holder.nota.setVisibility(r.visibilidadNota);
        holder.btnVerComprobante.setVisibility(r.visibilidadComprobante);

        // "Ver comprobante del reembolso": abre la imagen en el navegador / visor del celular
        holder.btnVerComprobante.setOnClickListener(v ->
                v.getContext().startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(r.urlComprobante))));
    }

    @Override
    public int getItemCount() {
        return listaReembolsos != null ? listaReembolsos.size() : 0;
    }

    public static class ViewHolderReembolso extends RecyclerView.ViewHolder {
        TextView titulo, monto, numero, fecha, nota;
        Button btnVerComprobante;

        public ViewHolderReembolso(@NonNull View itemView) {
            super(itemView);
            titulo = itemView.findViewById(R.id.tvTituloReembolso);
            monto = itemView.findViewById(R.id.tvMontoReembolso);
            numero = itemView.findViewById(R.id.tvNroReembolso);
            fecha = itemView.findViewById(R.id.tvFechaReembolso);
            nota = itemView.findViewById(R.id.tvNotaReembolso);
            btnVerComprobante = itemView.findViewById(R.id.btnVerComprobanteReembolso);
        }
    }
}
