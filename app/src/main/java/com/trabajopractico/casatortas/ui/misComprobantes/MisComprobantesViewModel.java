package com.trabajopractico.casatortas.ui.misComprobantes;

import android.app.Application;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trabajopractico.casatortas.ui.local.ComprobanteLocal;
import com.trabajopractico.casatortas.ui.local.ComprobanteStorage;

import java.util.List;

public class MisComprobantesViewModel extends AndroidViewModel {

    private MutableLiveData<List<ComprobanteLocal>> listaComprobantes;
    private MutableLiveData<Integer> visibilidadSinDatos;

    public MisComprobantesViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<ComprobanteLocal>> getListaComprobantes() {
        if (listaComprobantes == null) listaComprobantes = new MutableLiveData<>();
        return listaComprobantes;
    }

    // VISIBLE si todavía no hay comprobantes guardados
    public LiveData<Integer> getVisibilidadSinDatos() {
        if (visibilidadSinDatos == null) visibilidadSinDatos = new MutableLiveData<>(View.GONE);
        return visibilidadSinDatos;
    }

    // Lee los comprobantes guardados localmente en el dispositivo (RF009)
    public void obtenerComprobantes() {
        ComprobanteStorage storage = new ComprobanteStorage(getApplication());
        List<ComprobanteLocal> lista = storage.leerRegistros();
        listaComprobantes.setValue(lista);
        visibilidadSinDatos.setValue(lista.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
