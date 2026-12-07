package com.trabajopractico.casatortas.ui.carrito;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.trabajopractico.casatortas.R;
import com.trabajopractico.casatortas.modelo.ItemCarrito;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.ViewHolderItem> {

    // Avisos de los botones de cada fila (el Fragment se los pasa al ViewModel)
    public interface OnItemCarritoClick {
        void alCambiarCantidad(int tortaId, int cantidadNueva);
        void alQuitar(int tortaId);
    }

    private List<ItemCarrito> listaItems;
    private LayoutInflater inflater;
    private OnItemCarritoClick listener;

    public CarritoAdapter(List<ItemCarrito> items, LayoutInflater inflater, OnItemCarritoClick listener) {
        this.listaItems = items;
        this.inflater = inflater;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolderItem onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = inflater.inflate(R.layout.item_carrito, parent, false);
        return new ViewHolderItem(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderItem holder, int position) {
        ItemCarrito item = listaItems.get(position);

        holder.nombre.setText(item.getNombre());
        holder.cantidad.setText(String.valueOf(item.getCantidad()));

        NumberFormat nf = NumberFormat.getInstance(new Locale("es", "AR"));
        holder.precio.setText("$ " + nf.format(item.getPrecioUnitario()));
        holder.subtotal.setText("Subtotal: $ " + nf.format(item.getSubtotal()));

        // Botones de cantidad: se avisa la cantidad FINAL, no el delta.
        // Si baja a 0, el ViewModel quita el item.
        holder.btnMenos.setOnClickListener(v ->
                listener.alCambiarCantidad(item.getTortaId(), item.getCantidad() - 1));
        holder.btnMas.setOnClickListener(v ->
                listener.alCambiarCantidad(item.getTortaId(), item.getCantidad() + 1));

        // Click en "Quitar" (el back identifica el ítem por tortaId)
        holder.btnQuitar.setOnClickListener(v -> listener.alQuitar(item.getTortaId()));
    }

    @Override
    public int getItemCount() {
        return listaItems != null ? listaItems.size() : 0;
    }

    public static class ViewHolderItem extends RecyclerView.ViewHolder {
        TextView nombre, cantidad, precio, subtotal;
        Button btnQuitar, btnMenos, btnMas;

        public ViewHolderItem(@NonNull View itemView) {
            super(itemView);
            nombre = itemView.findViewById(R.id.tvNombreItem);
            cantidad = itemView.findViewById(R.id.tvCantidadItem);
            precio = itemView.findViewById(R.id.tvPrecioItem);
            subtotal = itemView.findViewById(R.id.tvSubtotalItem);
            btnQuitar = itemView.findViewById(R.id.btnQuitarItem);
            btnMenos = itemView.findViewById(R.id.btnMenosItem);
            btnMas = itemView.findViewById(R.id.btnMasItem);
        }
    }
}
