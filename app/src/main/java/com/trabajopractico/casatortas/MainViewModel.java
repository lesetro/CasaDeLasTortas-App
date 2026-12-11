package com.trabajopractico.casatortas;

import android.Manifest;
import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.google.firebase.messaging.FirebaseMessaging;
import com.trabajopractico.casatortas.modelo.DeviceTokenRequest;
import com.trabajopractico.casatortas.modelo.User;
import com.trabajopractico.casatortas.request.ApiClient;
import com.trabajopractico.casatortas.ui.util.Evento;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainViewModel extends AndroidViewModel {

    private MutableLiveData<User> usuarioMutable;
    private MutableLiveData<String> avatarUrl;
    private MutableLiveData<String[]> pedirPermisoNotif;

    private static final String CANAL_ID = "tortas_canal";
    private static final int NOTIF_ID = 1;

    public MainViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<User> getUsuario() {
        if (usuarioMutable == null) {
            usuarioMutable = new MutableLiveData<>();
        }
        return usuarioMutable;
    }

    // URL completa del avatar para la cabecera del menú (null = se queda el ícono de la app)
    public LiveData<String> getAvatarUrl() {
        if (avatarUrl == null) {
            avatarUrl = new MutableLiveData<>();
        }
        return avatarUrl;
    }

    // Permisos que la Activity tiene que pedirle al usuario (evento: solo si faltan)
    public LiveData<String[]> getPedirPermisoNotif() {
        if (pedirPermisoNotif == null) pedirPermisoNotif = new Evento<>();
        return pedirPermisoNotif;
    }

    // Al abrir la app: crea el canal de notificaciones y, si falta el permiso, avisa que hay que pedirlo
    public void prepararNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(
                    CANAL_ID, "Notificaciones de tortas", NotificationManager.IMPORTANCE_DEFAULT);
            canal.setDescription("Alertas de pedidos y pagos");
            getApplication().getSystemService(NotificationManager.class).createNotificationChannel(canal);
        }
        if (!tienePermisoNotificacion()) {
            pedirPermisoNotif.setValue(new String[]{Manifest.permission.POST_NOTIFICATIONS});
        }
    }

    // Antes de Android 13 no hace falta pedir permiso para notificar
    private boolean tienePermisoNotificacion() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(getApplication(), Manifest.permission.POST_NOTIFICATIONS)
                   == PackageManager.PERMISSION_GRANTED;
    }

    // Carga el perfil del comprador para mostrarlo en el header del drawer
    public void obtenerPerfil() {
        String token = ApiClient.tokenBearer(getApplication());
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ApiClient.MeResponse> call = api.me(token);

        call.enqueue(new Callback<ApiClient.MeResponse>() {
            @Override
            public void onResponse(Call<ApiClient.MeResponse> call, Response<ApiClient.MeResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().getUser() != null) {
                    User user = response.body().getUser();
                    usuarioMutable.postValue(user);
                    avatarUrl.postValue(urlCompleta(user.getAvatar()));
                    // Crashlytics: identifica los informes de fallo por el Id interno (no el email)
                    FirebaseCrashlytics.getInstance().setUserId(String.valueOf(user.getId()));
                }
            }

            @Override
            public void onFailure(Call<ApiClient.MeResponse> call, Throwable throwable) {
                Log.d("ErrorMain", "Error al cargar perfil", throwable);
            }
        });
    }

    // El avatar puede venir como URL completa o como ruta relativa del servidor (uploads/avatares/...)
    private static String urlCompleta(String avatar) {
        if (avatar == null || avatar.trim().isEmpty()) return null;
        return avatar.startsWith("http") ? avatar
                : ApiClient.BASE_URL + (avatar.startsWith("/") ? avatar.substring(1) : avatar);
    }

    // Obtiene el token FCM del celular y lo registra en el servidor (para recibir push)
    public void registrarTokenFcm() {
        FirebaseMessaging.getInstance().getToken().addOnSuccessListener(tokenFcm -> {
            String jwt = ApiClient.tokenBearer(getApplication());
            if (jwt == null || tokenFcm == null) return;
            ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
            Call<ResponseBody> call = api.registrarDeviceToken(jwt, new DeviceTokenRequest(tokenFcm));

            call.enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    Log.d("FCM", "Token registrado en el servidor: " + response.code());
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    Log.d("FCM", "No se pudo registrar el token", t);
                }
            });
        });
    }

    // Prueba de Crashlytics: cierra la app a propósito. El informe llega a Firebase al volver a abrirla.
    public void forzarFalloDePrueba() {
        FirebaseCrashlytics.getInstance().log("Fallo de prueba forzado desde el menú lateral");
        throw new RuntimeException("Prueba de Crashlytics (fallo forzado a propósito)");
    }

    // Muestra una notificación local (eventos de pago/pedido), si hay texto y permiso
    public void notificar(String mensaje) {
        if (mensaje == null || mensaje.isEmpty() || !tienePermisoNotificacion()) return;
        NotificationCompat.Builder builder = new NotificationCompat.Builder(getApplication(), CANAL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Casa de las Tortas")
                .setContentText(mensaje)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);
        getApplication().getSystemService(NotificationManager.class).notify(NOTIF_ID, builder.build());
    }
}
