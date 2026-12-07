package com.trabajopractico.casatortas.ui.checkout;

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

import com.trabajopractico.casatortas.R;
import com.trabajopractico.casatortas.databinding.FragmentCheckoutBinding;
import com.trabajopractico.casatortas.modelo.Venta;

public class CheckoutFragment extends Fragment {

    private CheckoutViewModel mViewModel;
    private FragmentCheckoutBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCheckoutBinding.inflate(inflater, container, false);
        mViewModel = new ViewModelProvider(this).get(CheckoutViewModel.class);

        mViewModel.getMensaje().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
        });

        mViewModel.getBotonHabilitado().observe(getViewLifecycleOwner(),
                habilitado -> binding.btnConfirmar.setEnabled(habilitado));
        mViewModel.getVisibilidadCarga().observe(getViewLifecycleOwner(),
                visibilidad -> binding.progressBar.setVisibility(visibilidad));

        // Datos para transferir (textos armados por el VM)
        mViewModel.getAliasTexto().observe(getViewLifecycleOwner(), texto -> binding.cardPago.tvAliasCheckout.setText(texto));
        mViewModel.getCbuTexto().observe(getViewLifecycleOwner(), texto -> binding.cardPago.tvCbuCheckout.setText(texto));
        mViewModel.getTitularTexto().observe(getViewLifecycleOwner(), texto -> binding.cardPago.tvTitularCheckout.setText(texto));

        // Observer de navegación: cuando el VM crea la venta, navega a la pantalla de pago
        mViewModel.getVentaCreada().observe(getViewLifecycleOwner(), new Observer<Venta>() {
            @Override
            public void onChanged(Venta venta) {
                if (venta == null) return;
                Bundle bundle = new Bundle();
                bundle.putSerializable("venta", venta);
                Navigation.findNavController(requireView())
                        .navigate(R.id.action_checkout_to_comprobante, bundle);
                mViewModel.consumirVentaCreada(); // evita rebote al volver atrás a checkout
            }
        });

        // Botón CONFIRMAR: solo pasa lo escrito al VM
        binding.btnConfirmar.setOnClickListener(v ->
                mViewModel.confirmarPedido(binding.etNotasEntrega.getText().toString()));

        mViewModel.cargarDatosPlataforma();
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
