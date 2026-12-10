package com.trabajopractico.casatortas.ui.carrito;

import android.app.Application;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trabajopractico.casatortas.modelo.ActualizarItemRequest;
import com.trabajopractico.casatortas.modelo.ItemCarrito;
import com.trabajopractico.casatortas.modelo.QuitarItemRequest;
import com.trabajopractico.casatortas.request.ApiClient;
import com.trabajopractico.casatortas.ui.util.Evento;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CarritoViewModel extends AndroidViewModel {

    private MutableLiveData<List<ItemCarrito>> listaItems;
    private MutableLiveData<String> mensajeMutable;
    private MutableLiveData<Integer> visibilidadCarga;
    private MutableLiveData<Integer> visibilidadVacio;
    private MutableLiveData<String> subtotalTexto;
    private MutableLiveData<String> descuentoTexto;
    private MutableLiveData<Integer> visibilidadDescuento;
    private MutableLiveData<String> totalTexto;

    public CarritoViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<ItemCarrito>> getListaItems() {
        if (listaItems == null) listaItems = new MutableLiveData<>();
        return listaItems;
    }

    public LiveData<String> getMensaje() {
        if (mensajeMutable == null) mensajeMutable = new Evento<>();
        return mensajeMutable;
    }

    // VISIBLE mientras se espera al servidor, GONE cuando termina
    public LiveData<Integer> getVisibilidadCarga() {
        if (visibilidadCarga == null) visibilidadCarga = new MutableLiveData<>(View.GONE);
        return visibilidadCarga;
    }

    // VISIBLE si el carrito no tiene ítems
    public LiveData<Integer> getVisibilidadVacio() {
        if (visibilidadVacio == null) visibilidadVacio = new MutableLiveData<>(View.GONE);
        return visibilidadVacio;
    }

    public LiveData<String> getSubtotalTexto() {
        if (subtotalTexto == null) subtotalTexto = new MutableLiveData<>();
        return subtotalTexto;
    }

    public LiveData<String> getDescuentoTexto() {
        if (descuentoTexto == null) descuentoTexto = new MutableLiveData<>();
        return descuentoTexto;
    }

    // VISIBLE solo si el servidor aplicó algún descuento
    public LiveData<Integer> getVisibilidadDescuento() {
        if (visibilidadDescuento == null) visibilidadDescuento = new MutableLiveData<>(View.GONE);
        return visibilidadDescuento;
    }

    public LiveData<String> getTotalTexto() {
        if (totalTexto == null) totalTexto = new MutableLiveData<>();
        return totalTexto;
    }

    // Publica la lista, los totales y el aviso de carrito vacío.
    // Los montos los calcula el SERVIDOR (total = subtotal - descuentos); la app no
    // suma nada. La comisión de la plataforma sale del total y la paga el vendedor,
    // por eso no se le muestra al comprador.
    private void publicarCarrito(List<ItemCarrito> items, double subtotal, double descuento, double total) {
        listaItems.postValue(items);

        NumberFormat nf = NumberFormat.getInstance(new Locale("es", "AR"));
        subtotalTexto.postValue("Subtotal: $ " + nf.format(subtotal));
        descuentoTexto.postValue("Descuentos: - $ " + nf.format(descuento));
        visibilidadDescuento.postValue(descuento > 0 ? View.VISIBLE : View.GONE);
        totalTexto.postValue("Total: $ " + nf.format(total));

        boolean vacio = items == null || items.isEmpty();
        visibilidadVacio.postValue(vacio ? View.VISIBLE : View.GONE);
    }

    // Obtiene el carrito actual del comprador logueado
    public void obtenerCarrito() {
        String token = ApiClient.tokenBearer(getApplication());
        visibilidadCarga.setValue(View.VISIBLE);
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ApiClient.CarritoResponse> call = api.getCarrito(token);

        call.enqueue(new Callback<ApiClient.CarritoResponse>() {
            @Override
            public void onResponse(Call<ApiClient.CarritoResponse> call, Response<ApiClient.CarritoResponse> response) {
                visibilidadCarga.postValue(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    // El backend devuelve el carrito envuelto: { items, subtotal, descuentoTotal, total }
                    ApiClient.CarritoResponse carrito = response.body();
                    publicarCarrito(carrito.getItems(), carrito.getSubtotal(),
                            carrito.getDescuentoTotal(), carrito.getTotal());
                } else {
                    mensajeMutable.postValue("No se obtuvo el carrito");
                }
            }

            @Override
            public void onFailure(Call<ApiClient.CarritoResponse> call, Throwable throwable) {
                visibilidadCarga.postValue(View.GONE);
                Log.d("ErrorCarrito", "Error al obtener carrito", throwable);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }

    // Cambia la cantidad de un item. Se manda la cantidad FINAL, no el delta.
    // El endpoint /actualizar rechaza cantidad 0 (400), así que si baja a 0 se quita el item.
    public void actualizarCantidad(int tortaId, int cantidad) {
        if (cantidad <= 0) {
            quitarItem(tortaId);
            return;
        }
        String token = ApiClient.tokenBearer(getApplication());
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ResponseBody> call = api.actualizarCantidad(token, new ActualizarItemRequest(tortaId, cantidad));

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    obtenerCarrito();
                } else {
                    mensajeMutable.postValue("No hay stock suficiente");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable throwable) {
                Log.d("ErrorCarrito", "Error al actualizar cantidad", throwable);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }

    // Quita un item del carrito (el backend lo identifica por tortaId)
    public void quitarItem(int tortaId) {
        String token = ApiClient.tokenBearer(getApplication());
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ResponseBody> call = api.quitarItem(token, new QuitarItemRequest(tortaId));

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    obtenerCarrito();
                } else {
                    mensajeMutable.postValue("Error al quitar ítem");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable throwable) {
                Log.d("ErrorCarrito", "Error al quitar ítem", throwable);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }

    // Vacia todo el carrito
    public void vaciarCarrito() {
        String token = ApiClient.tokenBearer(getApplication());
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ResponseBody> call = api.vaciarCarrito(token);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    publicarCarrito(null, 0, 0, 0);
                    mensajeMutable.postValue("Carrito vaciado");
                } else {
                    mensajeMutable.postValue("Error al vaciar el carrito");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable throwable) {
                Log.d("ErrorCarrito", "Error al vaciar carrito", throwable);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }
}
