package com.trabajopractico.casatortas.ui.seguimiento;

import android.app.Application;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.trabajopractico.casatortas.BuildConfig;
import com.trabajopractico.casatortas.R;
import com.trabajopractico.casatortas.modelo.DetalleVenta;
import com.trabajopractico.casatortas.modelo.ReembolsoVenta;
import com.trabajopractico.casatortas.modelo.Venta;
import com.trabajopractico.casatortas.modelo.VentaDetalle;
import com.trabajopractico.casatortas.request.ApiClient;
import com.trabajopractico.casatortas.ui.util.EstadoVentaUtil;
import com.trabajopractico.casatortas.ui.util.Evento;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SeguimientoViewModel extends AndroidViewModel {

    // Local de retiro (San Luis capital): el negocio es de RETIRO, no hay envío a domicilio
    private static final double LAT_LOCAL = -33.295830, LNG_LOCAL = -66.336860;

    private static final String[] PASOS = {"Pagada", "En preparación", "Listo para retirar", "Retirado"};
    private static final String[] DETALLE_PASOS = {"Recibimos tu pago", "El pastelero está preparando tu pedido",
            "Ya podés pasar a buscarlo", "¡Que lo disfrutes!"};

    private int ventaId;
    private VentaDetalle ventaActual;

    // Encabezado
    private MutableLiveData<String> numeroOrdenTexto, totalTexto, estadoTexto, entregaTexto, hintTexto, direccionTexto;
    private MutableLiveData<Integer> visibilidadEntrega, visibilidadHint;
    // Línea de tiempo / aviso
    private MutableLiveData<List<ItemPaso>> pasos;
    private MutableLiveData<String> avisoEstadoTexto;
    private MutableLiveData<Integer> visibilidadAvisoEstado;
    // Listas
    private MutableLiveData<List<ItemProducto>> productos;
    private MutableLiveData<List<ItemReembolso>> reembolsos;
    // Botones según el estado
    private MutableLiveData<Integer> visibilidadPagar, visibilidadConfirmar, visibilidadCancelar, visibilidadReclamo;
    // Mapa
    private MutableLiveData<MapaSeguimiento> mapaMutable;
    private MutableLiveData<Integer> visibilidadMapa, visibilidadAvisoSinMapa;
    // Eventos y avisos
    private MutableLiveData<Venta> ventaParaPagar;
    private MutableLiveData<Intent> intentComoLlegar;
    private MutableLiveData<Boolean> accionExitosa;
    private MutableLiveData<String> mensajeMutable;
    private MutableLiveData<Integer> visibilidadCarga;

    public SeguimientoViewModel(@NonNull Application application) {
        super(application);
    }

    // ── LiveData (se crean la primera vez que se piden) ──
    public LiveData<String> getNumeroOrdenTexto() {
        if (numeroOrdenTexto == null) numeroOrdenTexto = new MutableLiveData<>();
        return numeroOrdenTexto;
    }

    public LiveData<String> getTotalTexto() {
        if (totalTexto == null) totalTexto = new MutableLiveData<>();
        return totalTexto;
    }

    public LiveData<String> getEstadoTexto() {
        if (estadoTexto == null) estadoTexto = new MutableLiveData<>();
        return estadoTexto;
    }

    public LiveData<String> getEntregaTexto() {
        if (entregaTexto == null) entregaTexto = new MutableLiveData<>();
        return entregaTexto;
    }

    public LiveData<Integer> getVisibilidadEntrega() {
        if (visibilidadEntrega == null) visibilidadEntrega = new MutableLiveData<>(View.GONE);
        return visibilidadEntrega;
    }

    public LiveData<String> getHintTexto() {
        if (hintTexto == null) hintTexto = new MutableLiveData<>();
        return hintTexto;
    }

    public LiveData<Integer> getVisibilidadHint() {
        if (visibilidadHint == null) visibilidadHint = new MutableLiveData<>(View.GONE);
        return visibilidadHint;
    }

    public LiveData<String> getDireccionTexto() {
        if (direccionTexto == null) direccionTexto = new MutableLiveData<>();
        return direccionTexto;
    }

    public LiveData<List<ItemPaso>> getPasos() {
        if (pasos == null) pasos = new MutableLiveData<>();
        return pasos;
    }

    public LiveData<String> getAvisoEstadoTexto() {
        if (avisoEstadoTexto == null) avisoEstadoTexto = new MutableLiveData<>();
        return avisoEstadoTexto;
    }

    public LiveData<Integer> getVisibilidadAvisoEstado() {
        if (visibilidadAvisoEstado == null) visibilidadAvisoEstado = new MutableLiveData<>(View.GONE);
        return visibilidadAvisoEstado;
    }

    public LiveData<List<ItemProducto>> getProductos() {
        if (productos == null) productos = new MutableLiveData<>();
        return productos;
    }

    public LiveData<List<ItemReembolso>> getReembolsos() {
        if (reembolsos == null) reembolsos = new MutableLiveData<>();
        return reembolsos;
    }

    public LiveData<Integer> getVisibilidadPagar() {
        if (visibilidadPagar == null) visibilidadPagar = new MutableLiveData<>(View.GONE);
        return visibilidadPagar;
    }

    public LiveData<Integer> getVisibilidadConfirmar() {
        if (visibilidadConfirmar == null) visibilidadConfirmar = new MutableLiveData<>(View.GONE);
        return visibilidadConfirmar;
    }

    public LiveData<Integer> getVisibilidadCancelar() {
        if (visibilidadCancelar == null) visibilidadCancelar = new MutableLiveData<>(View.GONE);
        return visibilidadCancelar;
    }

    public LiveData<Integer> getVisibilidadReclamo() {
        if (visibilidadReclamo == null) visibilidadReclamo = new MutableLiveData<>(View.GONE);
        return visibilidadReclamo;
    }

    public LiveData<MapaSeguimiento> getMapa() {
        if (mapaMutable == null) mapaMutable = new MutableLiveData<>();
        return mapaMutable;
    }

    public LiveData<Integer> getVisibilidadMapa() {
        if (visibilidadMapa == null) visibilidadMapa = new MutableLiveData<>(View.VISIBLE);
        return visibilidadMapa;
    }

    public LiveData<Integer> getVisibilidadAvisoSinMapa() {
        if (visibilidadAvisoSinMapa == null) visibilidadAvisoSinMapa = new MutableLiveData<>(View.GONE);
        return visibilidadAvisoSinMapa;
    }

    public LiveData<Venta> getVentaParaPagar() {
        if (ventaParaPagar == null) ventaParaPagar = new Evento<>();
        return ventaParaPagar;
    }

    public LiveData<Intent> getIntentComoLlegar() {
        if (intentComoLlegar == null) intentComoLlegar = new Evento<>();
        return intentComoLlegar;
    }

    public LiveData<Boolean> getAccionExitosa() {
        if (accionExitosa == null) accionExitosa = new Evento<>();
        return accionExitosa;
    }

    public LiveData<String> getMensaje() {
        if (mensajeMutable == null) mensajeMutable = new Evento<>();
        return mensajeMutable;
    }

    public LiveData<Integer> getVisibilidadCarga() {
        if (visibilidadCarga == null) visibilidadCarga = new MutableLiveData<>(View.GONE);
        return visibilidadCarga;
    }

    // ── Carga ──

    // Lee el ventaId del Bundle (viene de Mis Compras) y trae el detalle del pedido
    public void cargarDetalle(Bundle args) {
        if (args == null) return;
        ventaId = args.getInt("ventaId", 0);
        String token = ApiClient.tokenBearer(getApplication());
        visibilidadCarga.setValue(View.VISIBLE);

        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<VentaDetalle> call = api.getDetalleVenta(token, ventaId);

        call.enqueue(new Callback<VentaDetalle>() {
            @Override
            public void onResponse(Call<VentaDetalle> call, Response<VentaDetalle> response) {
                visibilidadCarga.postValue(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    ventaActual = response.body();
                    publicarDetalle(ventaActual);
                } else {
                    mensajeMutable.postValue("No se obtuvo el pedido");
                }
            }

            @Override
            public void onFailure(Call<VentaDetalle> call, Throwable throwable) {
                visibilidadCarga.postValue(View.GONE);
                Log.d("ErrorSeguimiento", "Error al obtener pedido", throwable);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }

    // Arma todos los textos, listas y botones de la pantalla a partir del detalle
    private void publicarDetalle(VentaDetalle vd) {
        String estado = vd.getEstado();
        NumberFormat nf = NumberFormat.getInstance(new Locale("es", "AR"));

        numeroOrdenTexto.postValue("Orden #" + vd.getNumeroOrden());
        estadoTexto.postValue(EstadoVentaUtil.mostrar(estado));
        // Total vigente (calculado en el backend): total − productos cancelados/reembolsados
        double total = vd.getTotalVigente() > 0 ? vd.getTotalVigente() : vd.getTotal();
        totalTexto.postValue("$ " + nf.format(total));
        direccionTexto.postValue("Modalidad: retiro en el local");

        String entrega = vd.getFechaEntregaEstimada();
        boolean hayEntrega = entrega != null && entrega.length() >= 10;
        entregaTexto.postValue(hayEntrega ? "Entrega estimada: " + entrega.substring(0, 10) : "");
        visibilidadEntrega.postValue(hayEntrega ? View.VISIBLE : View.GONE);

        String hint = "ListaParaRetiro".equals(estado) ? "✅ ¡Listo! Retiralo en el local."
                : "Entregada".equals(estado) ? "Confirmá que lo retiraste para finalizar." : null;
        hintTexto.postValue(hint);
        visibilidadHint.postValue(hint != null ? View.VISIBLE : View.GONE);

        publicarLineaDeTiempo(estado);
        productos.postValue(armarProductos(vd));
        reembolsos.postValue(armarReembolsos(vd));

        // Botones según el estado (respetando lo que permite el backend):
        //  Pendiente: pagar o cancelar · Pagada: cancelar · PagoEnRevision/EnPreparacion/ListaParaRetiro: reclamo
        //  Entregada: confirmar retiro o reclamo · Cancelada/Reembolsada: nada (estado final)
        boolean puedePagar = "Pendiente".equals(estado);
        boolean puedeConfirmar = "Entregada".equals(estado);
        boolean puedeCancelar = "Pendiente".equals(estado) || "Pagada".equals(estado);
        boolean puedeReclamar = "PagoEnRevision".equals(estado) || "EnPreparacion".equals(estado)
                || "ListaParaRetiro".equals(estado) || "Entregada".equals(estado);
        visibilidadPagar.postValue(visible(puedePagar));
        visibilidadConfirmar.postValue(visible(puedeConfirmar));
        visibilidadCancelar.postValue(visible(puedeCancelar));
        visibilidadReclamo.postValue(visible(puedeReclamar));
    }

    // Línea de tiempo: Pagada → En preparación → Listo para retirar → Retirado.
    // Si el pedido está cancelado o reembolsado, en lugar de los pasos se muestra un aviso.
    private void publicarLineaDeTiempo(String estado) {
        if ("Cancelada".equals(estado) || "Reembolsada".equals(estado)) {
            avisoEstadoTexto.postValue("Cancelada".equals(estado)
                    ? "Este pedido fue cancelado." : "Este pedido fue reembolsado.");
            visibilidadAvisoEstado.postValue(View.VISIBLE);
            pasos.postValue(new ArrayList<>());
            return;
        }
        visibilidadAvisoEstado.postValue(View.GONE);

        int actual = indiceEstado(estado);
        int naranja = color(R.color.primario);
        int gris = color(R.color.gris_texto);
        int grisLinea = Color.parseColor("#E0E0E0");

        List<ItemPaso> lista = new ArrayList<>();
        for (int i = 0; i < PASOS.length; i++) {
            boolean hecho = i < actual;
            boolean esActual = i == actual;
            int fondo = hecho ? R.drawable.bg_paso_hecho
                    : esActual ? R.drawable.bg_paso_actual : R.drawable.bg_paso_pendiente;
            lista.add(new ItemPaso(
                    PASOS[i],
                    DETALLE_PASOS[i],
                    visible(hecho || esActual),
                    fondo,
                    hecho ? "✓" : "",
                    (hecho || esActual) ? naranja : gris,
                    esActual ? Typeface.BOLD : Typeface.NORMAL,
                    i < actual ? naranja : grisLinea,
                    visible(i < PASOS.length - 1)));
        }
        pasos.postValue(lista);
    }

    // Cada producto con su estado propio, la info de retiro y si se puede reclamar
    private List<ItemProducto> armarProductos(VentaDetalle vd) {
        List<ItemProducto> lista = new ArrayList<>();
        if (vd.getDetalles() == null) return lista;
        boolean primero = true;
        for (DetalleVenta d : vd.getDetalles()) {
            int colorEstado = color(EstadoVentaUtil.colorDetalleRes(d.getEstado()));

            // Info de retiro cuando el producto ya está listo o entregado
            boolean listoOEntregado = "Listo".equals(d.getEstado()) || "Entregado".equals(d.getEstado());
            String retiro = null;
            if (listoOEntregado && !vacio(d.getDireccionRetiro())) {
                StringBuilder sb = new StringBuilder("Retiro: ").append(d.getDireccionRetiro());
                if (!vacio(d.getHorarioRetiro())) sb.append("\nHorario: ").append(d.getHorarioRetiro());
                if (!vacio(d.getTelefonoVendedor())) sb.append("\nTel: ").append(d.getTelefonoVendedor());
                retiro = sb.toString();
            }

            lista.add(new ItemProducto(
                    vd.getId(),
                    d.getId(),
                    d.getNombreTorta(),
                    "x" + d.getCantidad(),
                    EstadoVentaUtil.mostrarDetalle(d.getEstado()),
                    ColorUtils.blendARGB(colorEstado, Color.BLACK, 0.25f),
                    ColorUtils.setAlphaComponent(colorEstado, 45),
                    retiro,
                    visible(retiro != null),
                    visible(d.isEnDisputa()),
                    visible(!d.isEnDisputa() && d.isPuedeReclamar()),
                    visible(!primero)));
            primero = false;
        }
        return lista;
    }

    // Una tarjeta por cada reembolso, con su comprobante (prueba de la devolución)
    private List<ItemReembolso> armarReembolsos(VentaDetalle vd) {
        List<ItemReembolso> lista = new ArrayList<>();
        if (vd.getReembolsos() == null) return lista;
        NumberFormat nf = NumberFormat.getInstance(new Locale("es", "AR"));
        for (ReembolsoVenta r : vd.getReembolsos()) {
            boolean procesado = "Procesado".equals(r.getEstado());
            String fecha = r.getFechaProcesado();
            boolean hayFecha = fecha != null && fecha.length() >= 10;
            String url = urlCompleta(r.getComprobanteUrl());
            lista.add(new ItemReembolso(
                    procesado ? "Reembolso realizado" : "Reembolso en proceso",
                    r.getProducto() + " — $ " + nf.format(r.getMonto()),
                    "N° transacción: " + r.getNumeroTransaccion(),
                    visible(!vacio(r.getNumeroTransaccion())),
                    hayFecha ? "Fecha: " + fecha.substring(0, 10) : "",
                    visible(hayFecha),
                    url,
                    visible(url != null),
                    visible(url == null && !procesado)));
        }
        return lista;
    }

    // ── Mapa ──

    // Sin clave de Google Maps se muestra un aviso tocable; con clave, el mapa con el local
    public void cargarMapa() {
        if (!BuildConfig.HAY_CLAVE_MAPS) {
            visibilidadMapa.setValue(View.GONE);
            visibilidadAvisoSinMapa.setValue(View.VISIBLE);
            return;
        }
        mapaMutable.setValue(new MapaSeguimiento());
    }

    // "Cómo llegar": arma el Intent para Google Maps (la app si está instalada, si no el genérico)
    public void solicitarComoLlegar() {
        Intent app = new Intent(Intent.ACTION_VIEW,
                Uri.parse("google.navigation:q=" + LAT_LOCAL + "," + LNG_LOCAL));
        app.setPackage("com.google.android.apps.maps");
        if (app.resolveActivity(getApplication().getPackageManager()) != null) {
            intentComoLlegar.setValue(app);
        } else {
            intentComoLlegar.setValue(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("geo:" + LAT_LOCAL + "," + LNG_LOCAL + "?q=Casa de las Tortas")));
        }
    }

    // ── Acciones ──

    // "Pagar ahora": arma la Venta para la pantalla de pago y avisa a la vista que navegue
    public void solicitarPago() {
        if (ventaActual == null) return;
        Venta venta = new Venta();
        venta.setId(ventaActual.getId());
        venta.setTotal(ventaActual.getTotal());
        venta.setEstado(ventaActual.getEstado());
        venta.setFecha(ventaActual.getFechaVenta());
        ventaParaPagar.setValue(venta);
    }

    public void confirmarRecepcion() {
        String token = ApiClient.tokenBearer(getApplication());
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ResponseBody> call = api.confirmarRecepcion(token, ventaId);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    mensajeMutable.postValue("¡Recepción confirmada! Gracias por tu compra.");
                    accionExitosa.postValue(true);
                } else {
                    mensajeMutable.postValue("No se pudo confirmar la recepción");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable throwable) {
                Log.d("ErrorSeguimiento", "Error al confirmar recepción", throwable);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }

    public void cancelar() {
        String token = ApiClient.tokenBearer(getApplication());
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ResponseBody> call = api.cancelarVenta(token, ventaId);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    mensajeMutable.postValue("Pedido cancelado");
                    accionExitosa.postValue(true);
                } else {
                    mensajeMutable.postValue("No se pudo cancelar (¿ya está en preparación?)");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable throwable) {
                Log.d("ErrorSeguimiento", "Error al cancelar", throwable);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }

    // ── Auxiliares ──

    private int indiceEstado(String estado) {
        if (estado == null) return -1;
        switch (estado) {
            case "Pagada": return 0;
            case "EnPreparacion": return 1;
            case "ListaParaRetiro":
            case "Enviada": return 2;
            case "Entregada": return 3;
            default: return -1; // Pendiente, PagoEnRevision…
        }
    }

    private int color(int res) {
        return ContextCompat.getColor(getApplication(), res);
    }

    private static int visible(boolean si) {
        return si ? View.VISIBLE : View.GONE;
    }

    private static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String urlCompleta(String archivo) {
        if (vacio(archivo)) return null;
        return archivo.startsWith("http") ? archivo
                : ApiClient.BASE_URL + (archivo.startsWith("/") ? archivo.substring(1) : archivo);
    }

    // El modelo del backend es de RETIRO en el local (no hay envío a domicilio).
    // Por eso el mapa solo marca el local donde se retira el pedido.
    public static class MapaSeguimiento implements OnMapReadyCallback {
        private final LatLng local = new LatLng(LAT_LOCAL, LNG_LOCAL);

        @Override
        public void onMapReady(@NonNull GoogleMap googleMap) {
            googleMap.addMarker(new MarkerOptions()
                    .position(local)
                    .title("Retirá tu pedido acá")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE)));
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(local, 16f));
        }
    }
}
