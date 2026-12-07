package com.trabajopractico.casatortas.ui.detalle;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.trabajopractico.casatortas.R;
import com.trabajopractico.casatortas.modelo.ImagenTorta;
import com.trabajopractico.casatortas.request.ApiClient;

import java.util.List;

// Galería horizontal de miniaturas en el detalle. Al tocar una, avisa cuál se eligió.
public class ImagenAdapter extends RecyclerView.Adapter<ImagenAdapter.ViewHolderImagen> {

    public interface OnImagenClick {
        void alElegir(String urlCompleta);
    }

    private final List<ImagenTorta> imagenes;
    private final LayoutInflater inflater;
    private final OnImagenClick listener;

    public ImagenAdapter(List<ImagenTorta> imagenes, LayoutInflater inflater, OnImagenClick listener) {
        this.imagenes = imagenes;
        this.inflater = inflater;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolderImagen onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = inflater.inflate(R.layout.item_imagen_torta, parent, false);
        return new ViewHolderImagen(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderImagen holder, int position) {
        ImagenTorta img = imagenes.get(position);
        String url = img.getUrlImagen();
        String urlCompleta = (url != null && url.startsWith("http")) ? url : ApiClient.BASE_URL + url;
        Glide.with(holder.itemView.getContext())
                .load(urlCompleta)
                .placeholder(R.drawable.loading)
                .error(R.drawable.loading)
                .into(holder.miniatura);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.alElegir(urlCompleta);
        });
    }

    @Override
    public int getItemCount() {
        return imagenes != null ? imagenes.size() : 0;
    }

    public static class ViewHolderImagen extends RecyclerView.ViewHolder {
        ImageView miniatura;

        public ViewHolderImagen(@NonNull View itemView) {
            super(itemView);
            miniatura = itemView.findViewById(R.id.ivMiniatura);
        }
    }
}
