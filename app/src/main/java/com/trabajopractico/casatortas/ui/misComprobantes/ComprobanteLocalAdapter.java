package com.trabajopractico.casatortas.ui.misComprobantes;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.trabajopractico.casatortas.R;
import com.trabajopractico.casatortas.ui.local.ComprobanteLocal;

import java.io.File;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ComprobanteLocalAdapter extends RecyclerView.Adapter<ComprobanteLocalAdapter.ViewHolderComprobante> {

    private List<ComprobanteLocal> listaComprobantes;
    private LayoutInflater inflater;

    public ComprobanteLocalAdapter(List<ComprobanteLocal> comprobantes, LayoutInflater inflater) {
        this.listaComprobantes = comprobantes;
        this.inflater = inflater;
    }

    @NonNull
    @Override
    public ViewHolderComprobante onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = inflater.inflate(R.layout.item_comprobante_local, parent, false);
        return new ViewHolderComprobante(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderComprobante holder, int position) {
        ComprobanteLocal comp = listaComprobantes.get(position);
        NumberFormat nf = NumberFormat.getInstance(new Locale("es", "AR"));

        holder.idVenta.setText("Compra #" + comp.idVenta);
        holder.fecha.setText("Fecha: " + comp.fecha);
        holder.monto.setText("Monto: $ " + nf.format(comp.monto));
        holder.estado.setText("Estado: " + comp.estado);

        // Imagen guardada en el celular (funciona sin conexión). Si no existe, Glide muestra el ícono.
        Glide.with(holder.itemView.getContext())
                .load(new File(comp.rutaImagen))
                .error(android.R.drawable.ic_menu_gallery)
                .into(holder.foto);
    }

    @Override
    public int getItemCount() {
        return listaComprobantes != null ? listaComprobantes.size() : 0;
    }

    public static class ViewHolderComprobante extends RecyclerView.ViewHolder {
        TextView idVenta, fecha, monto, estado;
        ImageView foto;

        public ViewHolderComprobante(@NonNull View itemView) {
            super(itemView);
            idVenta = itemView.findViewById(R.id.tvIdVentaLocal);
            fecha = itemView.findViewById(R.id.tvFechaLocal);
            monto = itemView.findViewById(R.id.tvMontoLocal);
            estado = itemView.findViewById(R.id.tvEstadoLocal);
            foto = itemView.findViewById(R.id.ivComprobanteLocal);
        }
    }
}
