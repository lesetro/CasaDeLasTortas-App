package com.trabajopractico.casatortas.ui.misCompras;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.trabajopractico.casatortas.databinding.FragmentMisComprasBinding;
import com.trabajopractico.casatortas.modelo.VentaResumen;

import java.util.List;

public class MisComprasFragment extends Fragment {

    private MisComprasViewModel mViewModel;
    private FragmentMisComprasBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMisComprasBinding.inflate(inflater, container, false);
        mViewModel = new ViewModelProvider(this).get(MisComprasViewModel.class);

        mViewModel.getListaVentas().observe(getViewLifecycleOwner(), new Observer<List<VentaResumen>>() {
            @Override
            public void onChanged(List<VentaResumen> ventas) {
                VentaResumenAdapter adapter = new VentaResumenAdapter(ventas, getLayoutInflater());
                binding.recyclerCompras.setAdapter(adapter);
                binding.recyclerCompras.setLayoutManager(new LinearLayoutManager(getContext()));
            }
        });

        mViewModel.getVisibilidadSinCompras().observe(getViewLifecycleOwner(),
                visibilidad -> binding.tvSinCompras.setVisibility(visibilidad));
        mViewModel.getVisibilidadCarga().observe(getViewLifecycleOwner(),
                visibilidad -> binding.progressBar.setVisibility(visibilidad));

        mViewModel.getMensaje().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
        });

        // Chips de filtro: las etiquetas las da el VM; al tocar uno se le avisa la posición
        String[] etiquetas = mViewModel.getEtiquetasFiltro();
        for (int i = 0; i < etiquetas.length; i++) {
            final int posicion = i;
            Chip chip = new Chip(requireContext());
            chip.setText(etiquetas[i]);
            chip.setCheckable(true);
            chip.setOnClickListener(v -> mViewModel.filtrar(posicion));
            binding.chipGroupEstados.addView(chip);
        }

        // Marca el chip del filtro elegido (lo decide el VM)
        mViewModel.getFiltroElegido().observe(getViewLifecycleOwner(), posicion ->
                ((Chip) binding.chipGroupEstados.getChildAt(posicion)).setChecked(true));

        mViewModel.cargarInicial();
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
