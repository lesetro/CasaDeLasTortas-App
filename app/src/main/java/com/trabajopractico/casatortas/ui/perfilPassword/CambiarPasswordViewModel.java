package com.trabajopractico.casatortas.ui.perfilPassword;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trabajopractico.casatortas.modelo.ChangePasswordRequest;
import com.trabajopractico.casatortas.request.ApiClient;
import com.trabajopractico.casatortas.ui.util.Evento;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CambiarPasswordViewModel extends AndroidViewModel {

    private MutableLiveData<String> mensajeMutable;
    private MutableLiveData<Boolean> exitosoMutable;

    public CambiarPasswordViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<String> getMensaje() {
        if (mensajeMutable == null) mensajeMutable = new Evento<>();
        return mensajeMutable;
    }

    public LiveData<Boolean> getExitoso() {
        if (exitosoMutable == null) exitosoMutable = new Evento<>();
        return exitosoMutable;
    }

    // Valida y cambia la contraseña usando PUT /api/PersonaApi/{id}/cambiar-password.
    // Primero pedimos /me para conocer el id de la persona logueada.
    public void cambiarPassword(String actual, String nueva) {
        if (actual.isEmpty() || nueva.isEmpty()) {
            mensajeMutable.setValue("Completá todos los campos");
            return;
        }
        if (nueva.length() < 6) {
            mensajeMutable.setValue("La nueva contraseña debe tener al menos 6 caracteres");
            return;
        }

        String token = ApiClient.tokenBearer(getApplication());
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ApiClient.MeResponse> call = api.me(token);

        call.enqueue(new Callback<ApiClient.MeResponse>() {
            @Override
            public void onResponse(Call<ApiClient.MeResponse> call, Response<ApiClient.MeResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getUser() != null) {
                    int personaId = response.body().getUser().getId();
                    enviarCambio(token, personaId, actual, nueva);
                } else {
                    mensajeMutable.postValue("No se pudo identificar el usuario");
                }
            }

            @Override
            public void onFailure(Call<ApiClient.MeResponse> call, Throwable t) {
                Log.d("ErrorPassword", "Error al obtener perfil", t);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }

    private void enviarCambio(String token, int personaId, String actual, String nueva) {
        ChangePasswordRequest body = new ChangePasswordRequest(actual, nueva);
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ResponseBody> call = api.cambiarPassword(token, personaId, body);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    // La contraseña guardada para la huella ya no sirve: se borra
                    // (se vuelve a guardar sola en el próximo ingreso con contraseña)
                    com.trabajopractico.casatortas.ui.util.BiometriaHelper.desactivar(getApplication());
                    mensajeMutable.postValue("Contraseña actualizada");
                    exitosoMutable.postValue(true);
                } else if (response.code() == 400) {
                    mensajeMutable.postValue("La contraseña actual no es correcta");
                } else {
                    mensajeMutable.postValue("No se pudo cambiar (código " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.d("ErrorPassword", "Error al cambiar contraseña", t);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }
}
