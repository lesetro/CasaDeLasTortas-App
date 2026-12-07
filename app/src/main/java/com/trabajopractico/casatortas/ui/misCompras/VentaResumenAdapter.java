package com.trabajopractico.casatortas.ui.misCompras;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.trabajopractico.casatortas.R;
import com.trabajopractico.casatortas.modelo.VentaResumen;
import com.trabajopractico.casatortas.request.ApiClient;
import com.trabajopractico.casatortas.ui.util.EstadoVentaUtil;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class VentaResumenAdapter extends RecyclerView.Adapter<VentaResumenAdapter.ViewHolderVenta> {

    private List<VentaResumen> listaVentas;
    private LayoutInflater inflater;

    public VentaResumenAdapter(List<VentaResumen> ventas, LayoutInflater inflater) {
        this.listaVentas = ventas;
        this.inflater = inflater;
    }

    @NonNull
    @Override
    public ViewHolderVenta onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = inflater.inflate(R.layout.item_venta, parent, false);
        return new ViewHolderVenta(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderVenta holder, int position) {
        VentaResumen venta = listaVentas.get(position);

        holder.numeroOrden.setText(venta.getPrimerProducto() != null
                ? venta.getPrimerProducto() + " · #" + venta.getNumeroOrden()
                : "Compra #" + venta.getNumeroOrden());
        holder.fecha.setText(venta.getFechaVenta() != null ? venta.getFechaVenta().substring(0, 10) : "");

        // Estado como pastilla de color (chip): el texto va blanco y el fondo se tiñe
        holder.estado.setText(EstadoVentaUtil.mostrar(venta.getEstado()));
        int colorEstado = ContextCompat.getColor(holder.itemView.getContext(),
                EstadoVentaUtil.colorRes(venta.getEstado()));
        holder.estado.setBackgroundTintList(android.content.res.ColorStateList.valueOf(colorEstado));

        NumberFormat nf = NumberFormat.getInstance(new Locale("es", "AR"));
        holder.total.setText("$ " + nf.format(venta.getTotal()));

        String url = venta.getImagenPrincipal();
        String urlCompleta = (url != null && url.startsWith("http")) ? url : ApiClient.BASE_URL + url;
        Glide.with(holder.itemView.getContext())
                .load(urlCompleta)
                .placeholder(R.drawable.loading)
                .error(R.drawable.loading)
                .into(holder.foto);

        // Click → seguimiento del pedido (le pasamos el ventaId)
        holder.itemView.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putInt("ventaId", venta.getId());
            Navigation.findNavController(v)
                    .navigate(R.id.action_misCompras_to_seguimiento, bundle);
        });
    }

    @Override
    public int getItemCount() {
        return listaVentas != null ? listaVentas.size() : 0;
    }

    public static class ViewHolderVenta extends RecyclerView.ViewHolder {
        TextView numeroOrden, fecha, estado, total;
        ImageView foto;

        public ViewHolderVenta(@NonNull View itemView) {
            super(itemView);
            numeroOrden = itemView.findViewById(R.id.tvNumeroOrden);
            fecha = itemView.findViewById(R.id.tvFechaVenta);
            estado = itemView.findViewById(R.id.tvEstadoVenta);
            total = itemView.findViewById(R.id.tvTotalVenta);
            foto = itemView.findViewById(R.id.ivVenta);
        }
    }
}
