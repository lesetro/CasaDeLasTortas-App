package com.trabajopractico.casatortas.ui.recuperar;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.trabajopractico.casatortas.databinding.ActivityRecuperarPasswordBinding;

public class RecuperarPasswordActivity extends AppCompatActivity {

    private ActivityRecuperarPasswordBinding binding;
    private RecuperarPasswordViewModel vm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRecuperarPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        vm = new ViewModelProvider(this).get(RecuperarPasswordViewModel.class);

        Glide.with(this)
                .load("https://images.unsplash.com/photo-1519915028121-7d3463d20b13?w=800")
                .centerCrop()
                .into(binding.ivHeaderFondo);

        vm.getMensaje().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String msg) {
                if (msg != null && !msg.isEmpty())
                    Toast.makeText(RecuperarPasswordActivity.this, msg, Toast.LENGTH_LONG).show();
            }
        });

        // Si se actualizó, vuelve al login
        vm.getExitoso().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean ok) {
                if (ok != null) finish();
            }
        });

        vm.getBotonHabilitado().observe(this, habilitado -> binding.btnRecuperar.setEnabled(habilitado));
        vm.getVisibilidadCarga().observe(this, visibilidad -> binding.progressBar.setVisibility(visibilidad));

        // Botón ENVIAR ENLACE: pasa lo escrito al VM (el VM valida)
        binding.btnRecuperar.setOnClickListener(v -> vm.recuperar(
                binding.etEmail.getText().toString()));

        binding.tvVolverLogin.setOnClickListener(v -> finish());
    }
}
