package com.trabajopractico.casatortas.ui.catalogo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.trabajopractico.casatortas.R;
import com.trabajopractico.casatortas.modelo.Torta;
import com.trabajopractico.casatortas.request.ApiClient;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class TortaAdapter extends RecyclerView.Adapter<TortaAdapter.ViewHolderTorta> {

    // Callback para "Agregar al carrito" desde el catálogo
    public interface OnAgregarClick {
        void alAgregar(Torta torta);
    }

    private List<Torta> listaTortas;
    private LayoutInflater inflater;
    private OnAgregarClick agregarListener;

    public TortaAdapter(List<Torta> tortas, LayoutInflater inflater, OnAgregarClick agregarListener) {
        this.listaTortas = tortas;
        this.inflater = inflater;
        this.agregarListener = agregarListener;
    }

    // Infla el card de cada torta
    @NonNull
    @Override
    public ViewHolderTorta onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = inflater.inflate(R.layout.item_torta, parent, false);
        return new ViewHolderTorta(itemView);
    }

    // Recorre la lista y carga los datos en cada card
    @Override
    public void onBindViewHolder(@NonNull ViewHolderTorta holder, int position) {
        Torta tortaActual = listaTortas.get(position);
        holder.nombre.setText(tortaActual.getNombre());
        holder.categoria.setText(tortaActual.getCategoria());

        // Formatear el precio como pesos argentinos
        NumberFormat nf = NumberFormat.getInstance(new Locale("es", "AR"));
        String precioFormateado = nf.format(tortaActual.getPrecio());
        holder.precio.setText("$ " + precioFormateado);

        // Cargar la imagen de la torta con Glide.
        // Las imagenes pueden venir como URL absoluta (http...) o relativa.
        String url = tortaActual.getImagenPrincipal();
        String urlCompleta = (url != null && url.startsWith("http")) ? url : ApiClient.BASE_URL + url;
        Glide.with(holder.itemView.getContext())
                .load(urlCompleta)
                .placeholder(R.drawable.loading)
                .error(R.drawable.loading)
                .into(holder.foto);

        // Click en el card: navega al detalle de la torta (NO compra directo)
        holder.itemView.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putSerializable("torta", tortaActual);
            Navigation.findNavController(v)
                    .navigate(R.id.action_catalogo_to_detalle, bundle);
        });

        // Botón "Agregar": compra directa desde el catálogo (sin entrar al detalle)
        holder.btnAgregar.setOnClickListener(v -> {
            if (agregarListener != null) agregarListener.alAgregar(tortaActual);
        });
    }

    @Override
    public int getItemCount() {
        return listaTortas != null ? listaTortas.size() : 0;
    }

    public static class ViewHolderTorta extends RecyclerView.ViewHolder {
        TextView nombre, categoria, precio;
        ImageView foto;
        MaterialButton btnAgregar;

        public ViewHolderTorta(@NonNull View itemView) {
            super(itemView);
            nombre = itemView.findViewById(R.id.tvNombreTorta);
            categoria = itemView.findViewById(R.id.tvCategoriaTorta);
            precio = itemView.findViewById(R.id.tvPrecioTorta);
            foto = itemView.findViewById(R.id.ivFotoTorta);
            btnAgregar = itemView.findViewById(R.id.btnAgregarItem);
        }
    }
}
