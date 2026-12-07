package com.trabajopractico.casatortas;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.trabajopractico.casatortas.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final String CANAL_ID = "tortas_canal";
    private static final int NOTIF_ID = 1;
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
            if (user != null) {
                tvNombre.setText(user.getNombre());
                tvRol.setText(user.getRol());
            }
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

        vm.getMensajeNotif().observe(this, msg -> {
            if (msg != null && !msg.isEmpty()) mostrarNotificacion(msg);
        });

        vm.obtenerPerfil();
        vm.registrarTokenFcm();

        crearCanalNotificacion();
        verificarPermisoNotificacion();
    }

    private void crearCanalNotificacion() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(
                    CANAL_ID, "Notificaciones de tortas", NotificationManager.IMPORTANCE_DEFAULT);
            canal.setDescription("Alertas de pedidos y pagos");
            getSystemService(NotificationManager.class).createNotificationChannel(canal);
        }
    }

    private boolean tienePermisoNotificacion() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    private void verificarPermisoNotificacion() {
        if (!tienePermisoNotificacion() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                    this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, CODIGO_PERMISO_NOTIF);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    public void mostrarNotificacion(String mensaje) {
        if (!tienePermisoNotificacion()) return;
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CANAL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Casa de las Tortas")
                .setContentText(mensaje)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).notify(NOTIF_ID, builder.build());
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = androidx.navigation.Navigation.findNavController(
                this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
}
