package com.trabajopractico.casatortas.ui.misCompras;

import android.app.Application;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trabajopractico.casatortas.modelo.VentaResumen;
import com.trabajopractico.casatortas.request.ApiClient;
import com.trabajopractico.casatortas.ui.util.Evento;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MisComprasViewModel extends AndroidViewModel {

    // Filtros: etiqueta visible ↔ estado que entiende el backend (null = todas)
    private static final String[] FILTRO_LABEL = {"Todas", "Pendiente", "En preparación", "Entregada"};
    private static final String[] FILTRO_ESTADO = {null, "Pendiente", "EnPreparacion", "Entregada"};

    private MutableLiveData<List<VentaResumen>> listaVentas;
    private MutableLiveData<String> mensajeMutable;
    private MutableLiveData<Integer> visibilidadCarga;
    private MutableLiveData<Integer> visibilidadSinCompras;
    private MutableLiveData<Integer> filtroElegido;

    public MisComprasViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<VentaResumen>> getListaVentas() {
        if (listaVentas == null) listaVentas = new MutableLiveData<>();
        return listaVentas;
    }

    public LiveData<String> getMensaje() {
        if (mensajeMutable == null) mensajeMutable = new Evento<>();
        return mensajeMutable;
    }

    public LiveData<Integer> getVisibilidadCarga() {
        if (visibilidadCarga == null) visibilidadCarga = new MutableLiveData<>(View.GONE);
        return visibilidadCarga;
    }

    // VISIBLE si no hay compras para mostrar
    public LiveData<Integer> getVisibilidadSinCompras() {
        if (visibilidadSinCompras == null) visibilidadSinCompras = new MutableLiveData<>(View.GONE);
        return visibilidadSinCompras;
    }

    // Posición del chip de filtro elegido (arranca en "Todas")
    public LiveData<Integer> getFiltroElegido() {
        if (filtroElegido == null) filtroElegido = new MutableLiveData<>(0);
        return filtroElegido;
    }

    // Etiquetas de los chips de filtro
    public String[] getEtiquetasFiltro() {
        return FILTRO_LABEL;
    }

    // El usuario tocó el chip de la posición indicada
    public void filtrar(int posicion) {
        filtroElegido.setValue(posicion);
        obtenerCompras(FILTRO_ESTADO[posicion]);
    }

    // Carga inicial: todas las compras
    public void cargarInicial() {
        filtrar(0);
    }

    // estado null = todas
    private void obtenerCompras(String estado) {
        String token = ApiClient.tokenBearer(getApplication());
        visibilidadCarga.setValue(View.VISIBLE);

        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ApiClient.MisComprasResponse> call = api.getMisCompras(token, 1, 50, estado);
        call.enqueue(new Callback<ApiClient.MisComprasResponse>() {
            @Override
            public void onResponse(Call<ApiClient.MisComprasResponse> call, Response<ApiClient.MisComprasResponse> response) {
                visibilidadCarga.postValue(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<VentaResumen> ventas = response.body().getVentas();
                    listaVentas.postValue(ventas);
                    boolean vacia = ventas == null || ventas.isEmpty();
                    visibilidadSinCompras.postValue(vacia ? View.VISIBLE : View.GONE);
                } else {
                    mensajeMutable.postValue("No se obtuvo el historial");
                }
            }

            @Override
            public void onFailure(Call<ApiClient.MisComprasResponse> call, Throwable throwable) {
                visibilidadCarga.postValue(View.GONE);
                Log.d("ErrorMisCompras", "Error al obtener historial", throwable);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }
}
