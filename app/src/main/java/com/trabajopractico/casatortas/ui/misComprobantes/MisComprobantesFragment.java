package com.trabajopractico.casatortas.ui.misComprobantes;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.trabajopractico.casatortas.databinding.FragmentMisComprobantesBinding;
import com.trabajopractico.casatortas.ui.local.ComprobanteLocal;

import java.util.List;

public class MisComprobantesFragment extends Fragment {

    private MisComprobantesViewModel mViewModel;
    private FragmentMisComprobantesBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMisComprobantesBinding.inflate(inflater, container, false);
        mViewModel = new ViewModelProvider(this).get(MisComprobantesViewModel.class);

        // Observer de la lista: arma el adapter con los comprobantes guardados en el celular
        mViewModel.getListaComprobantes().observe(getViewLifecycleOwner(), new Observer<List<ComprobanteLocal>>() {
            @Override
            public void onChanged(List<ComprobanteLocal> lista) {
                ComprobanteLocalAdapter adapter = new ComprobanteLocalAdapter(lista, getLayoutInflater());
                binding.recyclerComprobantes.setAdapter(adapter);
                binding.recyclerComprobantes.setLayoutManager(new LinearLayoutManager(getContext()));
            }
        });

        mViewModel.getVisibilidadSinDatos().observe(getViewLifecycleOwner(),
                visibilidad -> binding.tvSinDatos.setVisibility(visibilidad));

        mViewModel.obtenerComprobantes();
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
