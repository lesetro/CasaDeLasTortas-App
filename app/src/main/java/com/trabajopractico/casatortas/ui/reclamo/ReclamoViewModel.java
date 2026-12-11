package com.trabajopractico.casatortas.ui.reclamo;

import android.app.Application;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trabajopractico.casatortas.modelo.CrearDisputaRequest;
import com.trabajopractico.casatortas.modelo.VentaResumen;
import com.trabajopractico.casatortas.request.ApiClient;
import com.trabajopractico.casatortas.ui.util.Evento;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReclamoViewModel extends AndroidViewModel {

    // Motivos: etiqueta visible ↔ valor que espera el backend
    private static final String[] TIPO_LABEL = {
            "Solicitar reembolso / cancelación", "Producto no recibido",
            "Producto dañado", "Producto diferente"
    };
    private static final String[] TIPO_VALOR = {
            "SolicitudReembolso", "ProductoNoRecibido", "ProductoDaniado", "ProductoDiferente"
    };

    // Reclamo POR PRODUCTO (llega desde el seguimiento): compra y producto ya fijados
    private boolean reclamoPorProducto = false;
    private int ventaIdFijo, detalleVentaIdFijo;
    private List<VentaResumen> ventas = new ArrayList<>();

    private MutableLiveData<List<String>> etiquetasCompras;
    private MutableLiveData<List<String>> etiquetasMotivos;
    private MutableLiveData<String> tituloCompraTexto;
    private MutableLiveData<Integer> visibilidadCompras;
    private MutableLiveData<String> mensajeMutable;
    private MutableLiveData<Boolean> botonHabilitado;
    private MutableLiveData<Integer> visibilidadCarga;
    private MutableLiveData<Boolean> exitoso;

    public ReclamoViewModel(@NonNull Application application) {
        super(application);
    }

    // ── LiveData ──
    public LiveData<List<String>> getEtiquetasCompras() {
        if (etiquetasCompras == null) etiquetasCompras = new MutableLiveData<>();
        return etiquetasCompras;
    }

    public LiveData<List<String>> getEtiquetasMotivos() {
        if (etiquetasMotivos == null) etiquetasMotivos = new MutableLiveData<>(Arrays.asList(TIPO_LABEL));
        return etiquetasMotivos;
    }

    // "¿Sobre qué compra?" o "Reclamo sobre: <producto>"
    public LiveData<String> getTituloCompraTexto() {
        if (tituloCompraTexto == null) tituloCompraTexto = new MutableLiveData<>("¿Sobre qué compra?");
        return tituloCompraTexto;
    }

    // El desplegable de compras se oculta en el reclamo por producto
    public LiveData<Integer> getVisibilidadCompras() {
        if (visibilidadCompras == null) visibilidadCompras = new MutableLiveData<>(View.VISIBLE);
        return visibilidadCompras;
    }

    public LiveData<String> getMensaje() {
        if (mensajeMutable == null) mensajeMutable = new Evento<>();
        return mensajeMutable;
    }

    public LiveData<Boolean> getBotonHabilitado() {
        if (botonHabilitado == null) botonHabilitado = new MutableLiveData<>(true);
        return botonHabilitado;
    }

    public LiveData<Integer> getVisibilidadCarga() {
        if (visibilidadCarga == null) visibilidadCarga = new MutableLiveData<>(View.GONE);
        return visibilidadCarga;
    }

    public LiveData<Boolean> getExitoso() {
        if (exitoso == null) exitoso = new Evento<>();
        return exitoso;
    }

    // ── Carga ──

    // Lee el Bundle: si trae un producto, el reclamo es por ese producto; si no, carga las compras
    public void cargarArgumentos(Bundle args) {
        reclamoPorProducto = args != null && args.containsKey("detalleVentaId");
        if (reclamoPorProducto) {
            ventaIdFijo = args.getInt("ventaId");
            detalleVentaIdFijo = args.getInt("detalleVentaId");
            tituloCompraTexto.setValue("Reclamo sobre: " + args.getString("nombreProducto"));
            visibilidadCompras.setValue(View.GONE);
        } else {
            cargarVentas();
        }
    }

    // Carga las compras del usuario y arma la etiqueta de cada una para el desplegable
    private void cargarVentas() {
        String token = ApiClient.tokenBearer(getApplication());
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ApiClient.MisComprasResponse> call = api.getMisCompras(token, 1, 50, null);

        call.enqueue(new Callback<ApiClient.MisComprasResponse>() {
            @Override
            public void onResponse(Call<ApiClient.MisComprasResponse> call, Response<ApiClient.MisComprasResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getVentas() != null) {
                    ventas = response.body().getVentas();
                    NumberFormat nf = NumberFormat.getInstance(new Locale("es", "AR"));
                    List<String> etiquetas = new ArrayList<>();
                    for (VentaResumen v : ventas) {
                        etiquetas.add("#" + v.getNumeroOrden() + "  ·  $ " + nf.format(v.getTotal()));
                    }
                    etiquetasCompras.postValue(etiquetas);
                }
            }

            @Override
            public void onFailure(Call<ApiClient.MisComprasResponse> call, Throwable t) {
                Log.d("ErrorReclamo", "Error al cargar compras", t);
            }
        });
    }

    // ── Enviar ──

    // Botón ENVIAR: recibe las posiciones elegidas y lo escrito; valida y crea el reclamo
    public void enviar(int posicionCompra, int posicionMotivo, String descripcion) {
        int ventaId;
        Integer detalleVentaId = null;
        if (reclamoPorProducto) {
            ventaId = ventaIdFijo;
            detalleVentaId = detalleVentaIdFijo;
        } else {
            if (posicionCompra < 0 || posicionCompra >= ventas.size()) {
                mensajeMutable.setValue("Elegí una compra");
                return;
            }
            ventaId = ventas.get(posicionCompra).getId();
        }
        if (descripcion.trim().isEmpty()) {
            mensajeMutable.setValue("Contanos qué pasó");
            return;
        }
        String tipo = TIPO_VALOR[Math.max(0, posicionMotivo)];
        crearReclamo(ventaId, detalleVentaId, tipo, descripcion.trim());
    }

    // POST api/DisputaApi. detalleVentaId != null = reclamo de UN producto; null = toda la compra
    private void crearReclamo(int ventaId, Integer detalleVentaId, String tipo, String descripcion) {
        botonHabilitado.setValue(false);
        visibilidadCarga.setValue(View.VISIBLE);

        String token = ApiClient.tokenBearer(getApplication());
        CrearDisputaRequest body = new CrearDisputaRequest(ventaId, detalleVentaId, tipo, descripcion);
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ResponseBody> call = api.crearDisputa(token, body);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                botonHabilitado.postValue(true);
                visibilidadCarga.postValue(View.GONE);
                if (response.isSuccessful()) {
                    mensajeMutable.postValue("Reclamo enviado. El equipo lo va a revisar.");
                    exitoso.postValue(true);
                } else {
                    mensajeMutable.postValue("No se pudo enviar (¿ya hay un reclamo abierto para esa compra?)");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                botonHabilitado.postValue(true);
                visibilidadCarga.postValue(View.GONE);
                Log.d("ErrorReclamo", "Error al crear reclamo", t);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }
}
