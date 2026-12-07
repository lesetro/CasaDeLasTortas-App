package com.trabajopractico.casatortas.ui.registro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.trabajopractico.casatortas.MainActivity;
import com.trabajopractico.casatortas.databinding.ActivityRegistroBinding;

public class RegistroActivity extends AppCompatActivity {

    // Datos que manda el login cuando la cuenta de Google todavía no está registrada
    public static final String EXTRA_GOOGLE_EMAIL = "googleEmail";
    public static final String EXTRA_GOOGLE_NOMBRE = "googleNombre";

    private ActivityRegistroBinding binding;
    private RegistroViewModel vm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegistroBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        vm = new ViewModelProvider(this).get(RegistroViewModel.class);

        Glide.with(this)
                .load("https://images.unsplash.com/photo-1565958011703-44f9829ba187?w=800")
                .centerCrop()
                .into(binding.ivHeaderFondo);

        vm.getMensaje().observe(this, msg -> {
            if (msg != null && !msg.isEmpty())
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
        });

        // Registro OK → volver al login (el usuario verifica el mail y luego ingresa)
        vm.getRegistroExitoso().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean ok) {
                if (ok != null) finish(); // vuelve al login (que está debajo)
            }
        });

        // Registro con Google: email (ya verificado por Google) y nombre precargados por el VM
        vm.getEmailGoogle().observe(this, email -> binding.etEmail.setText(email));
        vm.getNombreGoogle().observe(this, nombre -> binding.etNombre.setText(nombre));
        vm.getEmailEditable().observe(this, editable -> binding.etEmail.setEnabled(editable));
        vm.cargarDatosGoogle(
                getIntent().getStringExtra(EXTRA_GOOGLE_EMAIL),
                getIntent().getStringExtra(EXTRA_GOOGLE_NOMBRE),
                savedInstanceState == null);

        // Registro con Google OK → entra directo a la app (no hace falta verificar el mail)
        vm.getIngresoDirecto().observe(this, rol -> {
            if (rol != null && !rol.isEmpty()) {
                Intent intent = new Intent(RegistroActivity.this, MainActivity.class);
                intent.putExtra("rol", rol);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        vm.getBotonHabilitado().observe(this, habilitado -> binding.btnRegistrar.setEnabled(habilitado));
        vm.getVisibilidadCarga().observe(this, visibilidad -> binding.progressBar.setVisibility(visibilidad));

        // Botón REGISTRARSE: pasa lo escrito al VM (el VM limpia espacios y valida)
        binding.btnRegistrar.setOnClickListener(v -> vm.registrar(
                binding.etNombre.getText().toString(),
                binding.etEmail.getText().toString(),
                binding.etTelefono.getText().toString(),
                binding.etDni.getText().toString(),
                binding.etPassword.getText().toString()));

        binding.tvYaTengoCuenta.setOnClickListener(v -> finish());
    }
}
