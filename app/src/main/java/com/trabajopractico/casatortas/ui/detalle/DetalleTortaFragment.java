package com.trabajopractico.casatortas.ui.detalle;

import android.content.Intent;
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

import com.bumptech.glide.Glide;
import com.google.android.gms.maps.SupportMapFragment;
import com.trabajopractico.casatortas.R;
import com.trabajopractico.casatortas.databinding.FragmentDetalleTortaBinding;
import com.trabajopractico.casatortas.modelo.ImagenTorta;
import com.trabajopractico.casatortas.modelo.Torta;

import java.util.List;

public class DetalleTortaFragment extends Fragment {

    private DetalleTortaViewModel mViewModel;
    private FragmentDetalleTortaBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDetalleTortaBinding.inflate(inflater, container, false);
        mViewModel = new ViewModelProvider(this).get(DetalleTortaViewModel.class);

        // Observer de la torta: campos directos sin transformación
        mViewModel.getTortaMutable().observe(getViewLifecycleOwner(), new Observer<Torta>() {
            @Override
            public void onChanged(Torta torta) {
                if (torta != null) {
                    binding.cardResumen.tvNombreDetalle.setText(torta.getNombre());
                    binding.cardDescripcion.tvDescripcionDetalle.setText(torta.getDescripcion());
                    binding.cardResumen.tvCategoriaDetalle.setText(torta.getCategoria());
                }
            }
        });

        // Observers de campos formateados (el VM arma cada texto)
        mViewModel.getPrecioMutable().observe(getViewLifecycleOwner(), precio -> {
            binding.cardResumen.tvPrecioDetalle.setText(precio);
            binding.tvPrecioBarra.setText(precio);
        });
        mViewModel.getCalificacionMutable().observe(getViewLifecycleOwner(), texto -> binding.cardResumen.tvCalificacionDetalle.setText(texto));
        mViewModel.getTamanioMutable().observe(getViewLifecycleOwner(), texto -> binding.cardDatos.tvTamanioDetalle.setText(texto));
        mViewModel.getTiempoMutable().observe(getViewLifecycleOwner(), texto -> binding.cardDatos.tvTiempoDetalle.setText(texto));
        mViewModel.getStockMutable().observe(getViewLifecycleOwner(), texto -> binding.cardDatos.tvStockDetalle.setText(texto));
        mViewModel.getPersonalizableMutable().observe(getViewLifecycleOwner(), texto -> binding.cardDatos.tvPersonalizableDetalle.setText(texto));
        mViewModel.getIngredientesMutable().observe(getViewLifecycleOwner(), texto -> binding.cardDescripcion.tvIngredientesDetalle.setText(texto));
        mViewModel.getVendedorMutable().observe(getViewLifecycleOwner(), texto -> binding.cardVendedor.tvVendedorDetalle.setText(texto));
        mViewModel.getEspecialidadMutable().observe(getViewLifecycleOwner(), texto -> binding.cardVendedor.tvEspecialidadDetalle.setText(texto));
        mViewModel.getDireccionMutable().observe(getViewLifecycleOwner(), texto -> binding.cardVendedor.tvDireccionRetiro.setText(texto));

        // Imagen principal (la URL ya viene completa desde el VM)
        mViewModel.getImagenPrincipalUrl().observe(getViewLifecycleOwner(), url ->
                Glide.with(this)
                        .load(url)
                        .placeholder(R.drawable.loading)
                        .error(R.drawable.loading)
                        .into(binding.ivFotoDetalle));

        // Galería de miniaturas: al tocar una se le avisa al VM
        mViewModel.getImagenesGaleria().observe(getViewLifecycleOwner(), new Observer<List<ImagenTorta>>() {
            @Override
            public void onChanged(List<ImagenTorta> imagenes) {
                binding.recyclerImagenes.setLayoutManager(new LinearLayoutManager(
                        getContext(), LinearLayoutManager.HORIZONTAL, false));
                binding.recyclerImagenes.setAdapter(new ImagenAdapter(
                        imagenes, getLayoutInflater(), url -> mViewModel.elegirImagen(url)));
            }
        });
        mViewModel.getVisibilidadGaleria().observe(getViewLifecycleOwner(),
                visibilidad -> binding.recyclerImagenes.setVisibility(visibilidad));

        mViewModel.getMensaje().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
        });

        // "Cómo llegar": el VM arma el Intent; la vista solo lo abre
        mViewModel.getIntentComoLlegar().observe(getViewLifecycleOwner(), new Observer<Intent>() {
            @Override
            public void onChanged(Intent intent) {
                if (intent == null) return;
                startActivity(intent);
                mViewModel.consumirComoLlegar();
            }
        });

        // Botones: solo avisan al VM
        binding.btnAgregarCarrito.setOnClickListener(v -> mViewModel.agregarAlCarrito());
        binding.cardVendedor.btnComoLlegarDetalle.setOnClickListener(v -> mViewModel.solicitarComoLlegar());
        binding.cardVendedor.mapaSinClaveDetalle.setOnClickListener(v -> mViewModel.solicitarComoLlegar());

        mViewModel.cargarDetalleTorta(getArguments());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Mapa (igual que InicioFragment de Inmobiliaria): el VM manda el MapaActual
        mViewModel.getMapaActual().observe(getViewLifecycleOwner(), new Observer<DetalleTortaViewModel.MapaActual>() {
            @Override
            public void onChanged(DetalleTortaViewModel.MapaActual mapaActual) {
                SupportMapFragment smf = (SupportMapFragment) getChildFragmentManager()
                        .findFragmentById(R.id.mapaContainer);
                if (smf != null) {
                    smf.getMapAsync(mapaActual);
                }
            }
        });
        mViewModel.getVisibilidadMapa().observe(getViewLifecycleOwner(),
                visibilidad -> binding.cardVendedor.mapaContainer.setVisibility(visibilidad));
        mViewModel.getVisibilidadAvisoSinMapa().observe(getViewLifecycleOwner(),
                visibilidad -> binding.cardVendedor.mapaSinClaveDetalle.setVisibility(visibilidad));

        mViewModel.cargarMapa();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
