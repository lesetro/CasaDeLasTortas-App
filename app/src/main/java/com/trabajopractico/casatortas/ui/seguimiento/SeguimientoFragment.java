package com.trabajopractico.casatortas.ui.seguimiento;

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
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.gms.maps.SupportMapFragment;
import com.trabajopractico.casatortas.R;
import com.trabajopractico.casatortas.databinding.FragmentSeguimientoBinding;
import com.trabajopractico.casatortas.modelo.Venta;

public class SeguimientoFragment extends Fragment {

    private SeguimientoViewModel mViewModel;
    private FragmentSeguimientoBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSeguimientoBinding.inflate(inflater, container, false);
        mViewModel = new ViewModelProvider(this).get(SeguimientoViewModel.class);

        // Encabezado (textos armados por el VM)
        mViewModel.getNumeroOrdenTexto().observe(getViewLifecycleOwner(), texto -> binding.cardResumen.tvNumeroOrden.setText(texto));
        mViewModel.getTotalTexto().observe(getViewLifecycleOwner(), texto -> binding.cardResumen.tvTotalSeguimiento.setText(texto));
        mViewModel.getEstadoTexto().observe(getViewLifecycleOwner(), texto -> binding.cardResumen.tvEstadoSeguimiento.setText(texto));
        mViewModel.getEntregaTexto().observe(getViewLifecycleOwner(), texto -> binding.cardResumen.tvEntregaEstimada.setText(texto));
        mViewModel.getVisibilidadEntrega().observe(getViewLifecycleOwner(), v -> binding.cardResumen.tvEntregaEstimada.setVisibility(v));
        mViewModel.getHintTexto().observe(getViewLifecycleOwner(), texto -> binding.cardResumen.tvHintRetiro.setText(texto));
        mViewModel.getVisibilidadHint().observe(getViewLifecycleOwner(), v -> binding.cardResumen.tvHintRetiro.setVisibility(v));
        mViewModel.getDireccionTexto().observe(getViewLifecycleOwner(), texto -> binding.cardRetiro.tvDireccionSeguimiento.setText(texto));

        // Línea de tiempo (o aviso si está cancelado/reembolsado)
        binding.cardEstado.recyclerPasos.setLayoutManager(new LinearLayoutManager(getContext()));
        mViewModel.getPasos().observe(getViewLifecycleOwner(), lista ->
                binding.cardEstado.recyclerPasos.setAdapter(new PasoSeguimientoAdapter(lista, getLayoutInflater())));
        mViewModel.getAvisoEstadoTexto().observe(getViewLifecycleOwner(), texto -> binding.cardEstado.tvAvisoEstado.setText(texto));
        mViewModel.getVisibilidadAvisoEstado().observe(getViewLifecycleOwner(), v -> binding.cardEstado.tvAvisoEstado.setVisibility(v));

        // Productos y reembolsos
        binding.cardProductos.recyclerProductos.setLayoutManager(new LinearLayoutManager(getContext()));
        mViewModel.getProductos().observe(getViewLifecycleOwner(), lista ->
                binding.cardProductos.recyclerProductos.setAdapter(new ProductoSeguimientoAdapter(lista, getLayoutInflater())));
        binding.cardProductos.recyclerReembolsos.setLayoutManager(new LinearLayoutManager(getContext()));
        mViewModel.getReembolsos().observe(getViewLifecycleOwner(), lista ->
                binding.cardProductos.recyclerReembolsos.setAdapter(new ReembolsoSeguimientoAdapter(lista, getLayoutInflater())));

        // Botones visibles según el estado (lo decide el VM)
        mViewModel.getVisibilidadPagar().observe(getViewLifecycleOwner(), v -> binding.btnPagarAhora.setVisibility(v));
        mViewModel.getVisibilidadConfirmar().observe(getViewLifecycleOwner(), v -> binding.btnConfirmarRecepcion.setVisibility(v));
        mViewModel.getVisibilidadCancelar().observe(getViewLifecycleOwner(), v -> binding.btnCancelarPedido.setVisibility(v));
        mViewModel.getVisibilidadReclamo().observe(getViewLifecycleOwner(), v -> binding.btnAbrirReclamo.setVisibility(v));

        mViewModel.getVisibilidadCarga().observe(getViewLifecycleOwner(), v -> binding.progressBar.setVisibility(v));
        mViewModel.getMensaje().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
        });

        // Observer de navegación: "Pagar ahora" → pantalla de pago con la venta
        mViewModel.getVentaParaPagar().observe(getViewLifecycleOwner(), new Observer<Venta>() {
            @Override
            public void onChanged(Venta venta) {
                if (venta == null) return;
                Bundle bundle = new Bundle();
                bundle.putSerializable("venta", venta);
                Navigation.findNavController(requireView()).navigate(R.id.action_seguimiento_to_comprobante, bundle);
                mViewModel.consumirVentaParaPagar();
            }
        });

        // Tras confirmar/cancelar, volvemos al historial
        mViewModel.getAccionExitosa().observe(getViewLifecycleOwner(), ok -> {
            if (ok == null) return;
            Navigation.findNavController(requireView()).popBackStack();
            mViewModel.consumirAccionExitosa();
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
        binding.btnPagarAhora.setOnClickListener(v -> mViewModel.solicitarPago());
        binding.btnConfirmarRecepcion.setOnClickListener(v -> mViewModel.confirmarRecepcion());
        binding.btnCancelarPedido.setOnClickListener(v -> mViewModel.cancelar());
        binding.cardRetiro.btnComoLlegar.setOnClickListener(v -> mViewModel.solicitarComoLlegar());
        binding.cardRetiro.mapaSinClave.setOnClickListener(v -> mViewModel.solicitarComoLlegar());
        binding.btnAbrirReclamo.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_seguimiento_to_reclamo));

        mViewModel.cargarDetalle(getArguments());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Mapa (igual que InicioFragment de Inmobiliaria): el VM manda el MapaSeguimiento
        mViewModel.getMapa().observe(getViewLifecycleOwner(), new Observer<SeguimientoViewModel.MapaSeguimiento>() {
            @Override
            public void onChanged(SeguimientoViewModel.MapaSeguimiento mapa) {
                SupportMapFragment smf = (SupportMapFragment) getChildFragmentManager()
                        .findFragmentById(R.id.mapaContainerSeguimiento);
                if (smf != null) {
                    smf.getMapAsync(mapa);
                }
            }
        });
        mViewModel.getVisibilidadMapa().observe(getViewLifecycleOwner(),
                v -> binding.cardRetiro.mapaContainerSeguimiento.setVisibility(v));
        mViewModel.getVisibilidadAvisoSinMapa().observe(getViewLifecycleOwner(),
                v -> binding.cardRetiro.mapaSinClave.setVisibility(v));

        mViewModel.cargarMapa();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
