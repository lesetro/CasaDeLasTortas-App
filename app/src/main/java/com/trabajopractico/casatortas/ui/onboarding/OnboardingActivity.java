package com.trabajopractico.casatortas.ui.onboarding;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.trabajopractico.casatortas.R;
import com.trabajopractico.casatortas.databinding.ActivityOnboardingBinding;
import com.trabajopractico.casatortas.ui.login.LoginActivity;

public class OnboardingActivity extends AppCompatActivity {

    private ActivityOnboardingBinding binding;
    private OnboardingViewModel vm;
    private ImageView[] dots;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        vm = new ViewModelProvider(this).get(OnboardingViewModel.class);

        // Las páginas (las arma el VM): ViewPager2 + adapter y un puntito por página
        vm.getItems().observe(this, items -> {
            binding.viewPagerOnboarding.setAdapter(new OnboardingAdapter(items, getLayoutInflater()));
            crearDots(items.size());
        });

        // Página actual: mueve el ViewPager y marca su puntito
        vm.getPaginaActual().observe(this, posicion -> {
            binding.viewPagerOnboarding.setCurrentItem(posicion);
            seleccionarDot(posicion);
        });

        // "SIGUIENTE" o "COMENZAR" (lo decide el VM)
        vm.getTextoBoton().observe(this, textoRes -> binding.btnSiguiente.setText(textoRes));

        // El VM indica cuándo pasar al login (bienvenida ya vista o terminada)
        vm.getIrAlLogin().observe(this, ir -> {
            if (ir == null) return;
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        // Deslizar y tocar el botón solo avisan al VM
        binding.viewPagerOnboarding.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                vm.paginaCambio(position);
            }
        });
        binding.btnSiguiente.setOnClickListener(v -> vm.siguiente());

        vm.iniciar();
    }

    // Crea un puntito (ImageView) por página
    private void crearDots(int cantidad) {
        dots = new ImageView[cantidad];
        binding.dotsContainer.removeAllViews();
        for (int i = 0; i < cantidad; i++) {
            dots[i] = new ImageView(this);
            dots[i].setImageResource(R.drawable.bg_dot_inactivo);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(8, 0, 8, 0);
            binding.dotsContainer.addView(dots[i], params);
        }
    }

    // Pinta el puntito de la página actual
    private void seleccionarDot(int posicion) {
        if (dots == null) return;
        for (int i = 0; i < dots.length; i++) {
            dots[i].setImageResource(i == posicion ? R.drawable.bg_dot_activo : R.drawable.bg_dot_inactivo);
        }
    }
}
