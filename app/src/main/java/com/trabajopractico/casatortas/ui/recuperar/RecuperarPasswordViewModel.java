package com.trabajopractico.casatortas.ui.recuperar;

import android.app.Application;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trabajopractico.casatortas.modelo.ResetPasswordRequest;
import com.trabajopractico.casatortas.request.ApiClient;
import com.trabajopractico.casatortas.ui.util.Validaciones;
import com.trabajopractico.casatortas.ui.util.Evento;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecuperarPasswordViewModel extends AndroidViewModel {

    private MutableLiveData<String> mensaje;
    private MutableLiveData<Boolean> exitoso;
    private MutableLiveData<Boolean> botonHabilitado;
    private MutableLiveData<Integer> visibilidadCarga;

    public RecuperarPasswordViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<String> getMensaje() {
        if (mensaje == null) {
            mensaje = new Evento<>();
        }
        return mensaje;
    }

    public LiveData<Boolean> getExitoso() {
        if (exitoso == null) {
            exitoso = new Evento<>();
        }
        return exitoso;
    }

    // El botón se deshabilita mientras se espera al servidor
    public LiveData<Boolean> getBotonHabilitado() {
        if (botonHabilitado == null) botonHabilitado = new MutableLiveData<>(true);
        return botonHabilitado;
    }

    public LiveData<Integer> getVisibilidadCarga() {
        if (visibilidadCarga == null) visibilidadCarga = new MutableLiveData<>(View.GONE);
        return visibilidadCarga;
    }

    private void cargando(boolean si) {
        botonHabilitado.postValue(!si);
        visibilidadCarga.postValue(si ? View.VISIBLE : View.GONE);
    }

    // Pide el enlace de recuperación: Firebase lo manda al correo y ahí se elige la nueva
    // contraseña. Después se ingresa normalmente con la nueva.
    public void recuperar(String email) {
        email = email.trim();
        if (Validaciones.vacio(email)) {
            mensaje.setValue("Ingresá tu email");
            return;
        }
        if (!Validaciones.emailValido(email)) {
            mensaje.setValue("Ingresá un email válido (ej: nombre@correo.com)");
            return;
        }
        cargando(true);

        ResetPasswordRequest body = new ResetPasswordRequest(email);
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ResponseBody> call = api.recuperarPassword(body);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                cargando(false);
                if (response.isSuccessful()) {
                    // Misma respuesta exista o no la cuenta (no se revela qué emails existen)
                    mensaje.setValue("Si el email está registrado, te enviamos un enlace. "
                            + "Abrilo, elegí tu nueva contraseña e ingresá con ella.");
                    exitoso.setValue(true);
                } else {
                    mensaje.setValue("No se pudo enviar el enlace. Intentá más tarde.");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                cargando(false);
                Log.d("ErrorRecuperar", "Error al pedir el enlace de recuperación", t);
                mensaje.setValue("Error de conexión");
            }
        });
    }
}
