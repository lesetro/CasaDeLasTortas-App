package com.trabajopractico.casatortas.ui.onboarding;

import android.content.Intent;
import android.os.Bundle;

import java.util.List;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        vm = new ViewModelProvider(this).get(OnboardingViewModel.class);

        // Las páginas (las arma el VM): ViewPager2 + adapter y un puntito por página
        vm.getItems().observe(this, items -> {
            binding.viewPagerOnboarding.setAdapter(new OnboardingAdapter(items, getLayoutInflater()));
        });

        // Página actual: mueve el ViewPager
        vm.getPaginaActual().observe(this, posicion -> binding.viewPagerOnboarding.setCurrentItem(posicion));

        // Puntitos: el VM dice qué dibujo lleva cada uno; la vista solo los dibuja
        vm.getDots().observe(this, this::dibujarDots);

        // "SIGUIENTE" o "COMENZAR" (lo decide el VM)
        vm.getTextoBoton().observe(this, textoRes -> binding.btnSiguiente.setText(textoRes));

        // El VM indica cuándo pasar al login (bienvenida ya vista o terminada)
        vm.getIrAlLogin().observe(this, ir -> {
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

    // Dibuja un puntito por página con el drawable que mandó el VM
    private void dibujarDots(List<Integer> drawables) {
        binding.dotsContainer.removeAllViews();
        for (int drawable : drawables) {
            ImageView dot = new ImageView(this);
            dot.setImageResource(drawable);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(8, 0, 8, 0);
            binding.dotsContainer.addView(dot, params);
        }
    }
}
