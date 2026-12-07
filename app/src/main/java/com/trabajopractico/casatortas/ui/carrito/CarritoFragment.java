package com.trabajopractico.casatortas.ui.carrito;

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

import com.trabajopractico.casatortas.R;
import com.trabajopractico.casatortas.databinding.FragmentCarritoBinding;
import com.trabajopractico.casatortas.modelo.ItemCarrito;

import java.util.List;

public class CarritoFragment extends Fragment {

    private CarritoViewModel mViewModel;
    private FragmentCarritoBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCarritoBinding.inflate(inflater, container, false);
        mViewModel = new ViewModelProvider(this).get(CarritoViewModel.class);

        // Observer de la lista: arma el adapter (los botones de cada fila avisan al VM)
        mViewModel.getListaItems().observe(getViewLifecycleOwner(), new Observer<List<ItemCarrito>>() {
            @Override
            public void onChanged(List<ItemCarrito> items) {
                CarritoAdapter adapter = new CarritoAdapter(items, getLayoutInflater(),
                        new CarritoAdapter.OnItemCarritoClick() {
                            @Override
                            public void alCambiarCantidad(int tortaId, int cantidadNueva) {
                                mViewModel.actualizarCantidad(tortaId, cantidadNueva);
                            }

                            @Override
                            public void alQuitar(int tortaId) {
                                mViewModel.quitarItem(tortaId);
                            }
                        });
                binding.recyclerCarrito.setAdapter(adapter);
                binding.recyclerCarrito.setLayoutManager(new LinearLayoutManager(getContext()));
            }
        });

        // Totales ya calculados y formateados por el VM
        mViewModel.getSubtotalTexto().observe(getViewLifecycleOwner(), texto -> binding.tvSubtotal.setText(texto));
        mViewModel.getDescuentoTexto().observe(getViewLifecycleOwner(), texto -> binding.tvDescuento.setText(texto));
        mViewModel.getVisibilidadDescuento().observe(getViewLifecycleOwner(),
                visibilidad -> binding.tvDescuento.setVisibility(visibilidad));
        mViewModel.getTotalTexto().observe(getViewLifecycleOwner(), texto -> binding.tvTotal.setText(texto));

        // Aviso "carrito vacío": el VM decide si se ve
        mViewModel.getVisibilidadVacio().observe(getViewLifecycleOwner(),
                visibilidad -> binding.tvCarritoVacio.setVisibility(visibilidad));

        mViewModel.getMensaje().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
        });

        mViewModel.getVisibilidadCarga().observe(getViewLifecycleOwner(),
                visibilidad -> binding.progressBar.setVisibility(visibilidad));

        binding.btnVaciarCarrito.setOnClickListener(v -> mViewModel.vaciarCarrito());
        binding.btnConfirmarPedido.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_carrito_to_checkout));

        mViewModel.obtenerCarrito();
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
