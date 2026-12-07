package com.trabajopractico.casatortas.ui.catalogo;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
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
import androidx.recyclerview.widget.GridLayoutManager;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;
import com.trabajopractico.casatortas.R;
import com.trabajopractico.casatortas.databinding.FragmentCatalogoBinding;
import com.trabajopractico.casatortas.modelo.Torta;

import java.util.List;

public class CatalogoFragment extends Fragment implements SensorEventListener {

    private static final float UMBRAL_SHAKE = 12.0f;

    private CatalogoViewModel mViewModel;
    private FragmentCatalogoBinding binding;

    private SensorManager sensorManager;
    private Sensor acelerometro;
    private long ultimoShake = 0;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCatalogoBinding.inflate(inflater, container, false);
        mViewModel = new ViewModelProvider(this).get(CatalogoViewModel.class);

        // Observer de la lista: arma el adapter y el grid de 2 columnas
        mViewModel.getListaTortas().observe(getViewLifecycleOwner(), new Observer<List<Torta>>() {
            @Override
            public void onChanged(List<Torta> tortas) {
                TortaAdapter adapter = new TortaAdapter(tortas, getLayoutInflater(),
                        torta -> mViewModel.agregarAlCarrito(torta.getId()));
                binding.recyclerCatalogo.setAdapter(adapter);
                GridLayoutManager glm = new GridLayoutManager(getContext(), 2, GridLayoutManager.VERTICAL, false);
                binding.recyclerCatalogo.setLayoutManager(glm);
            }
        });

        mViewModel.getMensaje().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null) Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
        });

        mViewModel.getVisibilidadCarga().observe(getViewLifecycleOwner(),
                visibilidad -> binding.progressBar.setVisibility(visibilidad));

        // FAB lupa: abre el panel de búsqueda (nombre + precio)
        binding.fabBuscar.setOnClickListener(v -> abrirBuscador());

        // FAB carrito
        binding.fabCarrito.setOnClickListener(v ->
                androidx.navigation.Navigation.findNavController(v).navigate(R.id.action_catalogo_to_carrito));

        // Chips de categoria
        String[] categorias = getResources().getStringArray(R.array.categorias_torta);
        for (String cat : categorias) {
            Chip chip = new Chip(requireContext());
            chip.setText(cat);
            chip.setCheckable(true);
            chip.setOnClickListener(v -> mViewModel.filtrarPorCategoria(chip.getText().toString()));
            binding.chipGroupCategorias.addView(chip);
        }

        // Sensor de sacudida para refrescar el catalogo
        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        mViewModel.obtenerListaTortas();
        return binding.getRoot();
    }

    // Panel deslizable para buscar por nombre y/o por rango de precio
    private void abrirBuscador() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View sheet = getLayoutInflater().inflate(R.layout.bottom_sheet_filtros, null);
        dialog.setContentView(sheet);

        TextInputEditText etNombre = sheet.findViewById(R.id.etBuscarSheet);
        TextInputEditText etMin = sheet.findViewById(R.id.etPrecioMinSheet);
        TextInputEditText etMax = sheet.findViewById(R.id.etPrecioMaxSheet);
        MaterialButton btnFiltrar = sheet.findViewById(R.id.btnFiltrarSheet);
        MaterialButton btnLimpiar = sheet.findViewById(R.id.btnLimpiarSheet);

        // El contenedor del panel trae fondo blanco cuadrado: lo hacemos transparente
        // para que se vean las esquinas redondeadas del diseño.
        dialog.setOnShowListener(d -> {
            View contenedor = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (contenedor != null) contenedor.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        });

        // Niveles de precio: cada chip le avisa al VM su nivel; el VM calcula el rango
        // con los precios reales del catálogo y lo publica para completar mínimo y máximo.
        sheet.findViewById(R.id.chipBajo).setOnClickListener(v -> mViewModel.elegirNivel(CatalogoViewModel.NIVEL_BAJO));
        sheet.findViewById(R.id.chipMedio).setOnClickListener(v -> mViewModel.elegirNivel(CatalogoViewModel.NIVEL_MEDIO));
        sheet.findViewById(R.id.chipAlto).setOnClickListener(v -> mViewModel.elegirNivel(CatalogoViewModel.NIVEL_ALTO));
        mViewModel.getRangoMinTexto().observe(getViewLifecycleOwner(), texto -> etMin.setText(texto));
        mViewModel.getRangoMaxTexto().observe(getViewLifecycleOwner(), texto -> etMax.setText(texto));

        // Cuando el VM aplicó el filtro, se cierra el panel
        mViewModel.getCerrarBuscador().observe(getViewLifecycleOwner(), cerrar -> {
            if (cerrar == null) return;
            dialog.dismiss();
            mViewModel.consumirCerrarBuscador();
        });

        // Al cerrar el panel se dejan de observar sus campos (se vuelven a observar al abrirlo)
        dialog.setOnDismissListener(d -> {
            mViewModel.getRangoMinTexto().removeObservers(getViewLifecycleOwner());
            mViewModel.getRangoMaxTexto().removeObservers(getViewLifecycleOwner());
            mViewModel.getCerrarBuscador().removeObservers(getViewLifecycleOwner());
        });

        // Botón BUSCAR (y la tecla "buscar" del teclado): pasa lo escrito al VM, que valida
        btnFiltrar.setOnClickListener(v -> mViewModel.buscarDesdePanel(
                etNombre.getText().toString(),
                etMin.getText().toString(),
                etMax.getText().toString()));
        etNombre.setOnEditorActionListener((tv, accion, ev) -> btnFiltrar.performClick());
        etMax.setOnEditorActionListener((tv, accion, ev) -> btnFiltrar.performClick());

        // Botón LIMPIAR: vuelve al catálogo completo
        btnLimpiar.setOnClickListener(v -> {
            mViewModel.limpiarFiltros();
            dialog.dismiss();
        });

        dialog.show();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (acelerometro != null)
            sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = event.values[0], y = event.values[1], z = event.values[2];
        float aceleracion = (float) Math.sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH;
        if (aceleracion > UMBRAL_SHAKE) {
            long ahora = System.currentTimeMillis();
            if (ahora - ultimoShake > 2000) {
                ultimoShake = ahora;
                mViewModel.refrescarPorSacudida();
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
