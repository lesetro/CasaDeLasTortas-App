package com.trabajopractico.casatortas;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.trabajopractico.casatortas.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final int CODIGO_PERMISO_NOTIF = 101;

    private ActivityMainBinding binding;
    private AppBarConfiguration mAppBarConfiguration;
    private MainViewModel vm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.appBarMain.toolbar);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);
        NavController navController = navHostFragment.getNavController();

        // Solo estas son "top-level" (muestran el hamburguesa). El resto (carrito,
        // detalle, checkout, comprobante, seguimiento...) muestran la flecha ← de volver.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_catalogo,
                R.id.nav_perfil,
                R.id.nav_mis_compras,
                R.id.nav_mis_comprobantes,
                R.id.nav_reclamo,
                R.id.nav_logout
        ).setOpenableLayout(binding.drawerLayout).build();

        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(binding.navView, navController);
        // Íconos propios del menú (cdlt_m_*): se muestran con sus colores, sin teñir
        binding.navView.setItemIconTintList(null);

        vm = new ViewModelProvider(this).get(MainViewModel.class);

        View header = binding.navView.getHeaderView(0);
        TextView tvNombre = header.findViewById(R.id.tvNombreHeader);
        TextView tvRol = header.findViewById(R.id.tvRolHeader);
        ImageView ivAvatar = header.findViewById(R.id.ivAvatarHeader);

        // Cabecera del menú: campos directos del usuario
        vm.getUsuario().observe(this, user -> {
            tvNombre.setText(user.getNombre());
            tvRol.setText(user.getRol());
        });

        // Avatar (la URL ya viene completa desde el VM; si no hay, queda el logo)
        vm.getAvatarUrl().observe(this, url ->
                Glide.with(this)
                        .load(url)
                        .placeholder(R.drawable.ic_logo_t)
                        .error(R.drawable.ic_logo_t)
                        .circleCrop()
                        .into(ivAvatar));

        // Prueba de Crashlytics: mantener presionado el avatar del menú lateral.
        // Cierra la app a propósito; el informe aparece en Firebase al volver a abrirla.
        ivAvatar.setOnLongClickListener(v -> {
            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                    .setTitle("Probar informe de fallos")
                    .setMessage("La app se va a cerrar a propósito para enviar un error de prueba a "
                            + "Firebase Crashlytics. Volvé a abrirla para que el informe se envíe.")
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Cerrar la app", (d, w) -> vm.forzarFalloDePrueba())
                    .show();
            return true;
        });

        // El VM avisa si falta el permiso de notificaciones: la Activity solo lo pide
        vm.getPedirPermisoNotif().observe(this, permisos ->
                ActivityCompat.requestPermissions(this, permisos, CODIGO_PERMISO_NOTIF));

        vm.obtenerPerfil();
        vm.registrarTokenFcm();

        vm.prepararNotificaciones();
    }


    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = androidx.navigation.Navigation.findNavController(
                this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
}
