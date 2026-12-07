package com.trabajopractico.casatortas.ui.comprobante;

import android.content.Intent;
import android.net.Uri;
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

import com.trabajopractico.casatortas.R;
import com.trabajopractico.casatortas.databinding.FragmentComprobanteBinding;

public class ComprobanteFragment extends Fragment {

    private ComprobanteViewModel mViewModel;
    private FragmentComprobanteBinding binding;

    // Atributos para el manejo de la galeria.
    // Van como atributos del Fragment (no del VM) porque son cosas de UI.
    private Intent intent;
    private ActivityResultLauncher<Intent> selector;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentComprobanteBinding.inflate(inflater, container, false);
        mViewModel = new ViewModelProvider(this).get(ComprobanteViewModel.class);

        // Total y estado del pedido (textos armados por el VM)
        mViewModel.getTotalTexto().observe(getViewLifecycleOwner(), texto -> binding.cardTotal.tvTotalComprobante.setText(texto));
        mViewModel.getEstadoTexto().observe(getViewLifecycleOwner(), texto -> binding.cardTotal.tvEstadoComprobante.setText(texto));

        // Datos para transferir
        mViewModel.getCbuTexto().observe(getViewLifecycleOwner(), texto -> binding.cardTransferir.tvCbuDestino.setText(texto));
        mViewModel.getAliasTexto().observe(getViewLifecycleOwner(), texto -> binding.cardTransferir.tvAlias.setText(texto));
        mViewModel.getTitularTexto().observe(getViewLifecycleOwner(), texto -> binding.cardTransferir.tvTitular.setText(texto));

        // Observador del Uri: mostrar la imagen elegida
        mViewModel.getmUri().observe(getViewLifecycleOwner(), new Observer<Uri>() {
            @Override
            public void onChanged(Uri uri) {
                binding.cardSubir.ivComprobante.setImageURI(uri);
            }
        });
        mViewModel.getVisibilidadImagen().observe(getViewLifecycleOwner(), visibilidad -> {
            binding.cardSubir.ivComprobante.setVisibility(visibilidad);
            binding.cardSubir.tvCambiarComprobante.setVisibility(visibilidad);
        });
        mViewModel.getVisibilidadPlaceholder().observe(getViewLifecycleOwner(),
                visibilidad -> binding.cardSubir.placeholderComprobante.setVisibility(visibilidad));

        mViewModel.getMensaje().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
        });

        mViewModel.getBotonHabilitado().observe(getViewLifecycleOwner(),
                habilitado -> binding.btnSubirComprobante.setEnabled(habilitado));

        // MercadoPago: el VM arma el Intent; la vista solo lo abre
        mViewModel.getIntentMercadoPago().observe(getViewLifecycleOwner(), new Observer<Intent>() {
            @Override
            public void onChanged(Intent intentMp) {
                if (intentMp == null) return;
                startActivity(intentMp);
                mViewModel.consumirMercadoPago();
            }
        });

        // Tras subir el comprobante con éxito → ir a Mis Compras
        mViewModel.getSubidoExitoso().observe(getViewLifecycleOwner(), new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean ok) {
                if (ok == null) return;
                Navigation.findNavController(requireView()).navigate(R.id.action_comprobante_to_misCompras);
                mViewModel.consumirSubidoExitoso();
            }
        });

        // Botones: solo avisan al VM
        binding.cardSubir.zonaComprobante.setOnClickListener(v -> selector.launch(intent));
        binding.cardTransferir.filaCbu.setOnClickListener(v -> mViewModel.copiarCbu());
        binding.cardTransferir.filaAlias.setOnClickListener(v -> mViewModel.copiarAlias());
        binding.cardTransferir.btnPagarMercadoPago.setOnClickListener(v -> mViewModel.abrirMercadoPago());
        binding.btnSubirComprobante.setOnClickListener(v -> mViewModel.subirComprobante());

        // Registrar el launcher de la galeria
        abrirGaleria();

        mViewModel.cargarVenta(getArguments());
        mViewModel.cargarDatosPlataforma();
        return binding.getRoot();
    }

    // Configura el intent y el launcher para abrir la galeria.
    // No abre la galeria todavia, solo deja todo registrado para cuando el usuario toque la zona.
    private void abrirGaleria() {
        // Solo imágenes (igual el VM valida el tipo, por si la galería deja elegir videos)
        intent = new Intent(Intent.ACTION_PICK);
        intent.setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*");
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
