package com.trabajopractico.casatortas.ui.detalle;

import android.app.Application;
import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.trabajopractico.casatortas.BuildConfig;
import com.trabajopractico.casatortas.modelo.AgregarItemRequest;
import com.trabajopractico.casatortas.modelo.ImagenTorta;
import com.trabajopractico.casatortas.modelo.Torta;
import com.trabajopractico.casatortas.request.ApiClient;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetalleTortaViewModel extends AndroidViewModel {

    private MutableLiveData<Torta> tortaMutable;
    private MutableLiveData<String> precioMutable;
    private MutableLiveData<String> calificacionMutable;
    private MutableLiveData<String> tamanioMutable;
    private MutableLiveData<String> tiempoMutable;
    private MutableLiveData<String> stockMutable;
    private MutableLiveData<String> personalizableMutable;
    private MutableLiveData<String> ingredientesMutable;
    private MutableLiveData<String> vendedorMutable;
    private MutableLiveData<String> especialidadMutable;
    private MutableLiveData<String> direccionMutable;
    private MutableLiveData<String> imagenPrincipalUrl;
    private MutableLiveData<List<ImagenTorta>> imagenesGaleria;
    private MutableLiveData<Integer> visibilidadGaleria;
    private MutableLiveData<Integer> visibilidadMapa;
    private MutableLiveData<Integer> visibilidadAvisoSinMapa;
    private MutableLiveData<MapaActual> mapaActual;
    private MutableLiveData<Intent> intentComoLlegar;
    private MutableLiveData<String> mensajeMutable;

    public DetalleTortaViewModel(@NonNull Application application) {
        super(application);
    }

    // ── LiveData (se crean la primera vez que se piden) ──
    public LiveData<Torta> getTortaMutable() {
        if (tortaMutable == null) tortaMutable = new MutableLiveData<>();
        return tortaMutable;
    }

    public LiveData<String> getPrecioMutable() {
        if (precioMutable == null) precioMutable = new MutableLiveData<>();
        return precioMutable;
    }

    public LiveData<String> getCalificacionMutable() {
        if (calificacionMutable == null) calificacionMutable = new MutableLiveData<>();
        return calificacionMutable;
    }

    public LiveData<String> getTamanioMutable() {
        if (tamanioMutable == null) tamanioMutable = new MutableLiveData<>();
        return tamanioMutable;
    }

    public LiveData<String> getTiempoMutable() {
        if (tiempoMutable == null) tiempoMutable = new MutableLiveData<>();
        return tiempoMutable;
    }

    public LiveData<String> getStockMutable() {
        if (stockMutable == null) stockMutable = new MutableLiveData<>();
        return stockMutable;
    }

    public LiveData<String> getPersonalizableMutable() {
        if (personalizableMutable == null) personalizableMutable = new MutableLiveData<>();
        return personalizableMutable;
    }

    public LiveData<String> getIngredientesMutable() {
        if (ingredientesMutable == null) ingredientesMutable = new MutableLiveData<>();
        return ingredientesMutable;
    }

    public LiveData<String> getVendedorMutable() {
        if (vendedorMutable == null) vendedorMutable = new MutableLiveData<>();
        return vendedorMutable;
    }

    public LiveData<String> getEspecialidadMutable() {
        if (especialidadMutable == null) especialidadMutable = new MutableLiveData<>();
        return especialidadMutable;
    }

    public LiveData<String> getDireccionMutable() {
        if (direccionMutable == null) direccionMutable = new MutableLiveData<>();
        return direccionMutable;
    }

    public LiveData<String> getImagenPrincipalUrl() {
        if (imagenPrincipalUrl == null) imagenPrincipalUrl = new MutableLiveData<>();
        return imagenPrincipalUrl;
    }

    public LiveData<List<ImagenTorta>> getImagenesGaleria() {
        if (imagenesGaleria == null) imagenesGaleria = new MutableLiveData<>();
        return imagenesGaleria;
    }

    public LiveData<Integer> getVisibilidadGaleria() {
        if (visibilidadGaleria == null) visibilidadGaleria = new MutableLiveData<>(View.GONE);
        return visibilidadGaleria;
    }

    public LiveData<Integer> getVisibilidadMapa() {
        if (visibilidadMapa == null) visibilidadMapa = new MutableLiveData<>(View.VISIBLE);
        return visibilidadMapa;
    }

    // Aviso "Tocá para ver el mapa" (cuando la app no tiene clave de Google Maps)
    public LiveData<Integer> getVisibilidadAvisoSinMapa() {
        if (visibilidadAvisoSinMapa == null) visibilidadAvisoSinMapa = new MutableLiveData<>(View.GONE);
        return visibilidadAvisoSinMapa;
    }

    public LiveData<MapaActual> getMapaActual() {
        if (mapaActual == null) mapaActual = new MutableLiveData<>();
        return mapaActual;
    }

    // Intent listo para abrir Google Maps (evento: se limpia con consumirComoLlegar)
    public LiveData<Intent> getIntentComoLlegar() {
        if (intentComoLlegar == null) intentComoLlegar = new MutableLiveData<>();
        return intentComoLlegar;
    }

    public LiveData<String> getMensaje() {
        if (mensajeMutable == null) mensajeMutable = new MutableLiveData<>();
        return mensajeMutable;
    }

    // ── Carga del detalle ──

    // Lee la torta del bundle, publica sus datos y arma todos los textos
    public void cargarDetalleTorta(Bundle args) {
        if (args == null) return;
        Torta torta = (Torta) args.getSerializable("torta");
        if (torta == null) return;

        tortaMutable.setValue(torta);
        publicarCamposFormateados(torta);
        imagenPrincipalUrl.setValue(urlCompleta(torta.getImagenPrincipal()));

        // Galería de miniaturas: solo si hay más de una imagen
        List<ImagenTorta> imagenes = torta.getImagenes();
        boolean hayGaleria = imagenes != null && imagenes.size() > 1;
        imagenesGaleria.setValue(imagenes);
        visibilidadGaleria.setValue(hayGaleria ? View.VISIBLE : View.GONE);
    }

    // Arma los textos formateados y los publica en sus LiveData
    private void publicarCamposFormateados(Torta t) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("es", "AR"));
        precioMutable.setValue("$ " + nf.format(t.getPrecio()));
        calificacionMutable.setValue(String.format(Locale.getDefault(), "★ %.1f", t.getCalificacion()));
        tamanioMutable.setValue(conValor(t.getTamanio(), "—"));
        tiempoMutable.setValue(t.getTiempoPreparacion() != null ? t.getTiempoPreparacion() + " día(s)" : "—");
        stockMutable.setValue(String.valueOf(t.getStock()));
        personalizableMutable.setValue(t.isPersonalizable() ? "Sí" : "No");
        ingredientesMutable.setValue(conValor(t.getIngredientes(), "No especificado"));
        vendedorMutable.setValue(t.getNombreVendedor() != null ? "Vendido por " + t.getNombreVendedor() : "");
        String esp = t.getEspecialidadVendedor();
        especialidadMutable.setValue(esVacio(esp) ? "" : "Especialidad: " + esp);
        direccionMutable.setValue(conValor(t.getDireccionVendedor(), "Dirección de retiro no disponible"));
    }

    // La galería avisa qué miniatura se tocó: pasa a ser la imagen principal
    public void elegirImagen(String url) {
        imagenPrincipalUrl.setValue(url);
    }

    // Las imágenes pueden venir como URL completa o como ruta relativa del servidor
    public static String urlCompleta(String url) {
        if (url == null || url.isEmpty()) return null;
        return url.startsWith("http") ? url : ApiClient.BASE_URL + url;
    }

    private static boolean esVacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String conValor(String s, String siVacio) {
        return esVacio(s) ? siVacio : s;
    }

    // ── Mapa ──

    // Sin clave de Google Maps el mapa sale gris: en ese caso se muestra un aviso tocable.
    // Con clave, se publica el MapaActual con la dirección del vendedor de esta torta.
    public void cargarMapa() {
        if (!BuildConfig.HAY_CLAVE_MAPS) {
            visibilidadMapa.setValue(View.GONE);
            visibilidadAvisoSinMapa.setValue(View.VISIBLE);
            return;
        }
        Torta torta = tortaMutable.getValue();
        mapaActual.setValue(new MapaActual(torta != null ? torta.getDireccionVendedor() : null));
    }

    // "Cómo llegar": arma el Intent para Google Maps (la app si está instalada, si no la web)
    public void solicitarComoLlegar() {
        Torta torta = tortaMutable.getValue();
        String dir = torta != null ? torta.getDireccionVendedor() : null;
        if (esVacio(dir)) {
            mensajeMutable.setValue("Este vendedor no cargó su dirección");
            return;
        }
        Intent app = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(dir)));
        app.setPackage("com.google.android.apps.maps");
        if (app.resolveActivity(getApplication().getPackageManager()) != null) {
            intentComoLlegar.setValue(app);
        } else {
            intentComoLlegar.setValue(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(dir))));
        }
    }

    // Se llama después de abrir Maps, para que al volver no se abra de nuevo
    public void consumirComoLlegar() {
        intentComoLlegar.setValue(null);
    }

    // ── Carrito ──

    // Agrega 1 unidad de la torta actual al carrito del comprador
    public void agregarAlCarrito() {
        Torta torta = tortaMutable.getValue();
        if (torta == null) return;
        String token = ApiClient.tokenBearer(getApplication());
        AgregarItemRequest body = new AgregarItemRequest(torta.getId(), 1);
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ResponseBody> call = api.agregarAlCarrito(token, body);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    mensajeMutable.postValue("Torta agregada al carrito");
                } else {
                    mensajeMutable.postValue("Error al agregar al carrito");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable throwable) {
                Log.d("ErrorDetalle", "Error al agregar al carrito", throwable);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }

    // La logica del mapa vive aca (igual que InicioViewModel.MapaActual de Inmobiliaria).
    // Geocodifica la dirección del vendedor (texto → coordenadas) para ubicar el retiro.
    public class MapaActual implements OnMapReadyCallback {

        // Fallback si la dirección está vacía o no se puede geocodificar (San Luis capital)
        private final LatLng SAN_LUIS = new LatLng(-33.295830, -66.336860);
        private final String direccion;

        public MapaActual(String direccion) {
            this.direccion = direccion;
        }

        @Override
        public void onMapReady(@NonNull GoogleMap googleMap) {
            if (esVacio(direccion)) {
                ponerMarcador(googleMap, SAN_LUIS, "Punto de retiro");
                return;
            }
            try {
                Geocoder geocoder = new Geocoder(getApplication(), new Locale("es", "AR"));
                // API 33+: versión asíncrona con listener (no bloquea el hilo principal)
                geocoder.getFromLocationName(direccion, 1, new Geocoder.GeocodeListener() {
                    @Override
                    public void onGeocode(@NonNull List<Address> addresses) {
                        LatLng pos = (addresses != null && !addresses.isEmpty())
                                ? new LatLng(addresses.get(0).getLatitude(), addresses.get(0).getLongitude())
                                : SAN_LUIS;
                        new Handler(Looper.getMainLooper()).post(() ->
                                ponerMarcador(googleMap, pos, "Retiro: " + direccion));
                    }

                    @Override
                    public void onError(String errorMessage) {
                        new Handler(Looper.getMainLooper()).post(() ->
                                ponerMarcador(googleMap, SAN_LUIS, "Punto de retiro"));
                    }
                });
            } catch (Exception e) {
                ponerMarcador(googleMap, SAN_LUIS, "Punto de retiro");
            }
        }

        private void ponerMarcador(GoogleMap googleMap, LatLng pos, String titulo) {
            googleMap.addMarker(new MarkerOptions().position(pos).title(titulo));
            CameraPosition cam = new CameraPosition.Builder().target(pos).zoom(15).tilt(30).build();
            googleMap.animateCamera(CameraUpdateFactory.newCameraPosition(cam));
        }
    }
}
