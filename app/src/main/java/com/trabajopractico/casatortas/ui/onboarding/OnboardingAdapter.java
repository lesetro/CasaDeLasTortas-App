package com.trabajopractico.casatortas.ui.onboarding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.trabajopractico.casatortas.R;

import java.util.List;

public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.ViewHolderOnboarding> {

    private List<OnboardingItem> listaItems;
    private LayoutInflater inflater;

    public OnboardingAdapter(List<OnboardingItem> items, LayoutInflater inflater) {
        this.listaItems = items;
        this.inflater = inflater;
    }

    @NonNull
    @Override
    public ViewHolderOnboarding onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = inflater.inflate(R.layout.item_onboarding, parent, false);
        return new ViewHolderOnboarding(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderOnboarding holder, int position) {
        OnboardingItem item = listaItems.get(position);
        holder.imagen.setImageResource(item.getImagenRes());
        holder.titulo.setText(item.getTitulo());
        holder.descripcion.setText(item.getDescripcion());
    }

    @Override
    public int getItemCount() {
        return listaItems != null ? listaItems.size() : 0;
    }

    public static class ViewHolderOnboarding extends RecyclerView.ViewHolder {
        ImageView imagen;
        TextView titulo, descripcion;

        public ViewHolderOnboarding(@NonNull View itemView) {
            super(itemView);
            imagen = itemView.findViewById(R.id.ivOnboarding);
            titulo = itemView.findViewById(R.id.tvTituloOnboarding);
            descripcion = itemView.findViewById(R.id.tvDescOnboarding);
        }
    }
}
