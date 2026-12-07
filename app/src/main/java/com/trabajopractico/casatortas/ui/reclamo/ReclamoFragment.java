package com.trabajopractico.casatortas.ui.reclamo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.trabajopractico.casatortas.databinding.FragmentReclamoBinding;

public class ReclamoFragment extends Fragment {

    private ReclamoViewModel mViewModel;
    private FragmentReclamoBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentReclamoBinding.inflate(inflater, container, false);
        mViewModel = new ViewModelProvider(this).get(ReclamoViewModel.class);

        // Foto de torta en el header (igual que el login; el naranja queda de fondo mientras carga)
        Glide.with(this)
                .load("https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=800")
                .centerCrop()
                .into(binding.headerBg);

        // Título y desplegable de compras (en el reclamo por producto el VM oculta las compras)
        mViewModel.getTituloCompraTexto().observe(getViewLifecycleOwner(), texto -> binding.tvLabelCompra.setText(texto));
        mViewModel.getVisibilidadCompras().observe(getViewLifecycleOwner(), v -> binding.spinnerCompras.setVisibility(v));

        // Opciones de los desplegables (etiquetas armadas por el VM)
        mViewModel.getEtiquetasMotivos().observe(getViewLifecycleOwner(), etiquetas ->
                binding.spinnerTipo.setAdapter(new ArrayAdapter<>(requireContext(),
                        android.R.layout.simple_spinner_dropdown_item, etiquetas)));
        mViewModel.getEtiquetasCompras().observe(getViewLifecycleOwner(), etiquetas ->
                binding.spinnerCompras.setAdapter(new ArrayAdapter<>(requireContext(),
                        android.R.layout.simple_spinner_dropdown_item, etiquetas)));

        mViewModel.getMensaje().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
        });
        mViewModel.getBotonHabilitado().observe(getViewLifecycleOwner(), h -> binding.btnEnviarReclamo.setEnabled(h));
        mViewModel.getVisibilidadCarga().observe(getViewLifecycleOwner(), v -> binding.progressBar.setVisibility(v));

        // Enviado con éxito → volver
        mViewModel.getExitoso().observe(getViewLifecycleOwner(), ok -> {
            if (ok == null) return;
            Navigation.findNavController(requireView()).popBackStack();
            mViewModel.consumirExitoso();
        });

        // Botón ENVIAR: pasa las posiciones elegidas y lo escrito; el VM valida
        binding.btnEnviarReclamo.setOnClickListener(v -> mViewModel.enviar(
                binding.spinnerCompras.getSelectedItemPosition(),
                binding.spinnerTipo.getSelectedItemPosition(),
                binding.etDescripcionReclamo.getText().toString()));

        mViewModel.cargarArgumentos(getArguments());
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
