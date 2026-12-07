package com.trabajopractico.casatortas.ui.perfil;

import android.content.Intent;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.trabajopractico.casatortas.R;
import com.trabajopractico.casatortas.databinding.FragmentPerfilBinding;
import com.trabajopractico.casatortas.modelo.CompradorPerfil;
import com.trabajopractico.casatortas.modelo.User;

public class PerfilFragment extends Fragment {

    private PerfilViewModel mViewModel;
    private FragmentPerfilBinding binding;

    // Atributos para el manejo de la galeria.
    // Van como atributos del Fragment (no del VM) porque son cosas de UI.
    private Intent intent;
    private ActivityResultLauncher<Intent> selector;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPerfilBinding.inflate(inflater, container, false);
        mViewModel = new ViewModelProvider(this).get(PerfilViewModel.class);

        // Foto de torta en el header (igual que el login; el naranja queda de fondo mientras carga)
        Glide.with(this)
                .load("https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=800")
                .centerCrop()
                .into(binding.headerBg);

        // Datos de la persona: campos directos (nombre/email/DNI no editables)
        mViewModel.getUsuario().observe(getViewLifecycleOwner(), new Observer<User>() {
            @Override
            public void onChanged(User user) {
                if (user != null) {
                    binding.tvNombrePerfil.setText(user.getNombre());
                    binding.etNombre.setText(user.getNombre());
                    binding.etEmail.setText(user.getEmail());
                    binding.etDni.setText(user.getDni());
                    binding.tvRol.setText(user.getRol());
                }
            }
        });

        // Avatar: el VM decide qué mostrar (la foto del servidor o la recién elegida)
        mViewModel.getAvatar().observe(getViewLifecycleOwner(), avatar ->
                Glide.with(this)
                        .load(avatar)
                        .placeholder(R.drawable.ic_logo_t)
                        .error(R.drawable.ic_logo_t)
                        .circleCrop()
                        .into(binding.cardAvatar.ivAvatarPerfil));

        // Datos editables (los que realmente se guardan en el comprador)
        mViewModel.getComprador().observe(getViewLifecycleOwner(), new Observer<CompradorPerfil>() {
            @Override
            public void onChanged(CompradorPerfil c) {
                if (c != null) {
                    binding.etTelefono.setText(c.getTelefono());
                    binding.etDireccion.setText(c.getDireccion());
                    binding.etCiudad.setText(c.getCiudad());
                }
            }
        });

        mViewModel.getMensaje().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
        });

        // Botón GUARDAR: pasa lo escrito al VM (el VM valida y sube la foto si hay una pendiente)
        binding.btnGuardarPerfil.setOnClickListener(v -> mViewModel.guardarPerfil(
                binding.etTelefono.getText().toString(),
                binding.etDireccion.getText().toString(),
                binding.etCiudad.getText().toString()));

        // Botón CAMBIAR CONTRASEÑA: navega al fragment de cambiar contraseña
        binding.btnCambiarPassword.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_perfil_to_cambiar_password));

        // Tocar el avatar abre la galería
        binding.cardAvatar.ivAvatarPerfil.setOnClickListener(v -> selector.launch(intent));

        // Registrar el launcher de la galeria
        abrirGaleria();

        mViewModel.obtenerPerfil();
        return binding.getRoot();
    }

    // Configura el intent y el launcher para abrir la galeria (el resultado va al VM)
    private void abrirGaleria() {
        intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        selector = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult resultado) {
                        mViewModel.recibirFoto(resultado);
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
