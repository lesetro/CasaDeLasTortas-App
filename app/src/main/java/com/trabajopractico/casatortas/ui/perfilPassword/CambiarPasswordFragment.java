package com.trabajopractico.casatortas.ui.perfilPassword;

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

import com.bumptech.glide.Glide;
import com.trabajopractico.casatortas.databinding.FragmentCambiarPasswordBinding;

public class CambiarPasswordFragment extends Fragment {

    private CambiarPasswordViewModel mViewModel;
    private FragmentCambiarPasswordBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCambiarPasswordBinding.inflate(inflater, container, false);
        mViewModel = new ViewModelProvider(this).get(CambiarPasswordViewModel.class);

        Glide.with(this)
                .load("https://images.unsplash.com/photo-1519915028121-7d3463d20b13?w=800")
                .centerCrop()
                .into(binding.ivHeaderFondo);

        mViewModel.getMensaje().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
        });

        mViewModel.getExitoso().observe(getViewLifecycleOwner(), new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean ok) {
                if (Boolean.TRUE.equals(ok)) requireActivity().onBackPressed();
            }
        });

        binding.btnGuardar.setOnClickListener(v -> {
            String actual = binding.etPasswordActual.getText().toString();
            String nueva = binding.etPasswordNueva.getText().toString();
            mViewModel.cambiarPassword(actual, nueva);
        });

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
