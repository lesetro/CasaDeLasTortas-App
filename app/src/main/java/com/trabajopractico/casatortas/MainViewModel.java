package com.trabajopractico.casatortas;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.google.firebase.messaging.FirebaseMessaging;
import com.trabajopractico.casatortas.modelo.DeviceTokenRequest;
import com.trabajopractico.casatortas.modelo.User;
import com.trabajopractico.casatortas.request.ApiClient;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainViewModel extends AndroidViewModel {

    private MutableLiveData<User> usuarioMutable;
    private MutableLiveData<String> avatarUrl;
    private MutableLiveData<String> mensajeNotif;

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

    public LiveData<String> getMensajeNotif() {
        if (mensajeNotif == null) {
            mensajeNotif = new MutableLiveData<>();
        }
        return mensajeNotif;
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
            ApiClient.getServicio().registrarDeviceToken(jwt, new DeviceTokenRequest(tokenFcm))
                    .enqueue(new Callback<ResponseBody>() {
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

    // Dispara una notificacion local (eventos de pago/pedido)
    public void notificar(String mensaje) {
        mensajeNotif.postValue(mensaje);
    }
}
