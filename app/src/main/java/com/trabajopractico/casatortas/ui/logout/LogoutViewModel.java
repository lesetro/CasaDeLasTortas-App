package com.trabajopractico.casatortas.ui.logout;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trabajopractico.casatortas.request.ApiClient;
import com.trabajopractico.casatortas.ui.util.Evento;

public class LogoutViewModel extends AndroidViewModel {

    private MutableLiveData<Boolean> cerrarSesion;

    public LogoutViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Boolean> getCerrarSesion() {
        if (cerrarSesion == null) {
            cerrarSesion = new Evento<>();
        }
        return cerrarSesion;
    }

    public void cerrarSesion() {
        ApiClient.borrarToken(getApplication());
        cerrarSesion.setValue(true);
    }
}
