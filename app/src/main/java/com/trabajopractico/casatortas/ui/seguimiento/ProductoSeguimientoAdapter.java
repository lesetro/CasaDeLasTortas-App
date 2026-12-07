package com.trabajopractico.casatortas.ui.seguimiento;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import com.trabajopractico.casatortas.R;

import java.util.List;

// Productos del pedido en el seguimiento: estado propio, info de retiro y reclamo por producto
public class ProductoSeguimientoAdapter extends RecyclerView.Adapter<ProductoSeguimientoAdapter.ViewHolderProducto> {

    private final List<ItemProducto> listaProductos;
    private final LayoutInflater inflater;

    public ProductoSeguimientoAdapter(List<ItemProducto> productos, LayoutInflater inflater) {
        this.listaProductos = productos;
        this.inflater = inflater;
    }

    @NonNull
    @Override
    public ViewHolderProducto onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = inflater.inflate(R.layout.item_producto_seguimiento, parent, false);
        return new ViewHolderProducto(itemView);
    }

    // Carga en el ítem los valores que ya armó el ViewModel
    @Override
    public void onBindViewHolder(@NonNull ViewHolderProducto holder, int position) {
        ItemProducto p = listaProductos.get(position);
        holder.separador.setVisibility(p.visibilidadSeparador);
        holder.nombre.setText(p.nombre);
        holder.cantidad.setText(p.cantidad);
        holder.estado.setText(p.estado);
        holder.estado.setTextColor(p.colorTextoEstado);
        holder.estado.setBackgroundTintList(ColorStateList.valueOf(p.colorFondoEstado));
        holder.retiro.setText(p.retiro);
        holder.retiro.setVisibility(p.visibilidadRetiro);
        holder.enReclamo.setVisibility(p.visibilidadEnReclamo);
        holder.btnReclamar.setVisibility(p.visibilidadReclamar);

        // "Reclamar este producto": navega al reclamo con la compra y el producto fijados
        holder.btnReclamar.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putInt("ventaId", p.ventaId);
            bundle.putInt("detalleVentaId", p.detalleVentaId);
            bundle.putString("nombreProducto", p.nombre);
            Navigation.findNavController(v).navigate(R.id.action_seguimiento_to_reclamo, bundle);
        });
    }

    @Override
    public int getItemCount() {
        return listaProductos != null ? listaProductos.size() : 0;
    }

    public static class ViewHolderProducto extends RecyclerView.ViewHolder {
        View separador;
        TextView nombre, cantidad, estado, retiro, enReclamo;
        Button btnReclamar;

        public ViewHolderProducto(@NonNull View itemView) {
            super(itemView);
            separador = itemView.findViewById(R.id.vSeparadorProducto);
            nombre = itemView.findViewById(R.id.tvNombreProducto);
            cantidad = itemView.findViewById(R.id.tvCantidadProducto);
            estado = itemView.findViewById(R.id.tvEstadoProducto);
            retiro = itemView.findViewById(R.id.tvRetiroProducto);
            enReclamo = itemView.findViewById(R.id.tvEnReclamoProducto);
            btnReclamar = itemView.findViewById(R.id.btnReclamarProducto);
        }
    }
}
