package com.trabajopractico.casatortas.ui.checkout;

import android.app.Application;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trabajopractico.casatortas.modelo.CrearVentaRequest;
import com.trabajopractico.casatortas.modelo.DatosPlataforma;
import com.trabajopractico.casatortas.modelo.Venta;
import com.trabajopractico.casatortas.request.ApiClient;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CheckoutViewModel extends AndroidViewModel {

    private MutableLiveData<Venta> ventaCreadaMutable;
    private MutableLiveData<String> mensajeMutable;
    private MutableLiveData<Boolean> botonHabilitado;
    private MutableLiveData<Integer> visibilidadCarga;
    private MutableLiveData<String> aliasTexto;
    private MutableLiveData<String> cbuTexto;
    private MutableLiveData<String> titularTexto;

    public CheckoutViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<String> getAliasTexto() {
        if (aliasTexto == null) aliasTexto = new MutableLiveData<>();
        return aliasTexto;
    }

    public LiveData<String> getCbuTexto() {
        if (cbuTexto == null) cbuTexto = new MutableLiveData<>();
        return cbuTexto;
    }

    public LiveData<String> getTitularTexto() {
        if (titularTexto == null) titularTexto = new MutableLiveData<>();
        return titularTexto;
    }

    public LiveData<Venta> getVentaCreada() {
        if (ventaCreadaMutable == null) ventaCreadaMutable = new MutableLiveData<>();
        return ventaCreadaMutable;
    }

    public LiveData<String> getMensaje() {
        if (mensajeMutable == null) mensajeMutable = new MutableLiveData<>();
        return mensajeMutable;
    }

    // El botón Confirmar se deshabilita mientras se crea el pedido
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

    // Se llama después de navegar a comprobante. Limpia el evento para que, al volver
    // atrás a Checkout, el observer NO se vuelva a disparar y rebote de nuevo a comprobante.
    public void consumirVentaCreada() {
        if (ventaCreadaMutable != null) ventaCreadaMutable.setValue(null);
    }

    // Trae el CBU/alias de la plataforma para transferir y arma los textos
    public void cargarDatosPlataforma() {
        String token = ApiClient.tokenBearer(getApplication());
        ApiClient.getServicio().getDatosPlataforma(token).enqueue(new Callback<DatosPlataforma>() {
            @Override
            public void onResponse(Call<DatosPlataforma> call, Response<DatosPlataforma> response) {
                if (response.isSuccessful() && response.body() != null) {
                    DatosPlataforma datos = response.body();
                    aliasTexto.postValue("Alias: " + datos.getAliasCBU());
                    cbuTexto.postValue("CBU: " + datos.getCbu());
                    titularTexto.postValue("Titular: " + datos.getTitularCuenta());
                }
            }

            @Override
            public void onFailure(Call<DatosPlataforma> call, Throwable t) {
                Log.d("ErrorCheckout", "Error al traer datos de plataforma", t);
            }
        });
    }

    // Crea la venta a partir del carrito. Modelo de RETIRO: la "dirección de entrega"
    // es el local (el backend exige el campo, así que mandamos un valor fijo).
    public void confirmarPedido(String notasEntrega) {
        String token = ApiClient.tokenBearer(getApplication());
        cargando(true);

        CrearVentaRequest body = new CrearVentaRequest(notasEntrega.trim(), "Retiro en el local");
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ApiClient.CrearVentaResponse> call = api.crearVenta(token, body);

        call.enqueue(new Callback<ApiClient.CrearVentaResponse>() {
            @Override
            public void onResponse(Call<ApiClient.CrearVentaResponse> call, Response<ApiClient.CrearVentaResponse> response) {
                cargando(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    ApiClient.CrearVentaResponse r = response.body();
                    // El backend devuelve ventaId/total/estado; armamos la Venta
                    // para pasarla a la pantalla de comprobante.
                    Venta venta = new Venta();
                    venta.setId(r.getVentaId());
                    venta.setTotal(r.getTotal());
                    venta.setEstado(r.getEstado());
                    venta.setFecha(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date()));
                    ventaCreadaMutable.postValue(venta);
                } else {
                    mensajeMutable.postValue("Error al crear el pedido");
                }
            }

            @Override
            public void onFailure(Call<ApiClient.CrearVentaResponse> call, Throwable throwable) {
                cargando(false);
                Log.d("ErrorCheckout", "Error al crear el pedido", throwable);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }
}
