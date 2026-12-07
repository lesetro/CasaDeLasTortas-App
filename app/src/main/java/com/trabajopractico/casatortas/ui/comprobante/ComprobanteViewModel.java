package com.trabajopractico.casatortas.ui.comprobante;

import static android.app.Activity.RESULT_OK;

import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.activity.result.ActivityResult;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trabajopractico.casatortas.modelo.DatosPlataforma;
import com.trabajopractico.casatortas.modelo.Venta;
import com.trabajopractico.casatortas.request.ApiClient;
import com.trabajopractico.casatortas.ui.local.ComprobanteStorage;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.text.NumberFormat;
import java.util.Locale;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ComprobanteViewModel extends AndroidViewModel {

    private static final String PAQUETE_MERCADOPAGO = "com.mercadopago.wallet";

    private Venta venta;         // el pedido que se está pagando (llega en el Bundle)
    private String cbu, alias;   // datos de la plataforma, para copiarlos

    private MutableLiveData<Uri> uriMutableLiveData;
    private MutableLiveData<String> mensajeMutable;
    private MutableLiveData<Boolean> botonHabilitado;
    private MutableLiveData<Boolean> subidoExitoso;
    private MutableLiveData<String> totalTexto;
    private MutableLiveData<String> estadoTexto;
    private MutableLiveData<String> cbuTexto;
    private MutableLiveData<String> aliasTexto;
    private MutableLiveData<String> titularTexto;
    private MutableLiveData<Integer> visibilidadImagen;
    private MutableLiveData<Integer> visibilidadPlaceholder;
    private MutableLiveData<Intent> intentMercadoPago;

    public ComprobanteViewModel(@NonNull Application application) {
        super(application);
    }

    // ── LiveData ──
    public LiveData<Uri> getmUri() {
        if (uriMutableLiveData == null) uriMutableLiveData = new MutableLiveData<>();
        return uriMutableLiveData;
    }

    public LiveData<String> getMensaje() {
        if (mensajeMutable == null) mensajeMutable = new MutableLiveData<>();
        return mensajeMutable;
    }

    public LiveData<Boolean> getBotonHabilitado() {
        if (botonHabilitado == null) botonHabilitado = new MutableLiveData<>(true);
        return botonHabilitado;
    }

    public LiveData<Boolean> getSubidoExitoso() {
        if (subidoExitoso == null) subidoExitoso = new MutableLiveData<>();
        return subidoExitoso;
    }

    public LiveData<String> getTotalTexto() {
        if (totalTexto == null) totalTexto = new MutableLiveData<>();
        return totalTexto;
    }

    public LiveData<String> getEstadoTexto() {
        if (estadoTexto == null) estadoTexto = new MutableLiveData<>();
        return estadoTexto;
    }

    public LiveData<String> getCbuTexto() {
        if (cbuTexto == null) cbuTexto = new MutableLiveData<>();
        return cbuTexto;
    }

    public LiveData<String> getAliasTexto() {
        if (aliasTexto == null) aliasTexto = new MutableLiveData<>();
        return aliasTexto;
    }

    public LiveData<String> getTitularTexto() {
        if (titularTexto == null) titularTexto = new MutableLiveData<>();
        return titularTexto;
    }

    // La imagen elegida (y la etiqueta "Tocá para cambiarla") se ven solo si hay imagen
    public LiveData<Integer> getVisibilidadImagen() {
        if (visibilidadImagen == null) visibilidadImagen = new MutableLiveData<>(View.GONE);
        return visibilidadImagen;
    }

    // El ícono "Tocá para elegir la imagen" se ve mientras no haya imagen
    public LiveData<Integer> getVisibilidadPlaceholder() {
        if (visibilidadPlaceholder == null) visibilidadPlaceholder = new MutableLiveData<>(View.VISIBLE);
        return visibilidadPlaceholder;
    }

    // Intent listo para abrir MercadoPago (evento: se limpia con consumirMercadoPago)
    public LiveData<Intent> getIntentMercadoPago() {
        if (intentMercadoPago == null) intentMercadoPago = new MutableLiveData<>();
        return intentMercadoPago;
    }

    // ── Carga ──

    // Lee la venta del Bundle y arma el total y el estado
    public void cargarVenta(Bundle args) {
        if (args == null) return;
        venta = (Venta) args.getSerializable("venta");
        if (venta == null) return;
        NumberFormat nf = NumberFormat.getInstance(new Locale("es", "AR"));
        totalTexto.setValue("$ " + nf.format(venta.getTotal()));
        estadoTexto.setValue(venta.getEstado());
    }

    // Trae el CBU/alias de la plataforma para mostrar a dónde transferir
    public void cargarDatosPlataforma() {
        String token = ApiClient.tokenBearer(getApplication());
        ApiClient.getServicio().getDatosPlataforma(token).enqueue(new Callback<DatosPlataforma>() {
            @Override
            public void onResponse(Call<DatosPlataforma> call, Response<DatosPlataforma> response) {
                if (response.isSuccessful() && response.body() != null) {
                    DatosPlataforma datos = response.body();
                    cbu = datos.getCbu();
                    alias = datos.getAliasCBU();
                    cbuTexto.postValue(cbu);
                    aliasTexto.postValue(alias);
                    titularTexto.postValue("Titular: " + datos.getTitularCuenta());
                }
            }

            @Override
            public void onFailure(Call<DatosPlataforma> call, Throwable t) {
                Log.d("ErrorComprobante", "Error al traer datos de plataforma", t);
            }
        });
    }

    // ── Copiar y MercadoPago ──

    public void copiarCbu() {
        copiar("CBU", cbu);
    }

    public void copiarAlias() {
        copiar("Alias", alias);
    }

    // Copia un valor al portapapeles del celular y avisa
    private boolean copiar(String etiqueta, String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            mensajeMutable.setValue("Todavía no cargaron los datos de pago");
            return false;
        }
        ClipboardManager cm = (ClipboardManager) getApplication().getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText(etiqueta, valor.trim()));
        mensajeMutable.setValue(etiqueta + " copiado: " + valor.trim());
        return true;
    }

    // Copia el CBU y arma el Intent de MercadoPago: la app si está instalada, si no la web
    public void abrirMercadoPago() {
        copiar("CBU", cbu);
        Intent app = getApplication().getPackageManager().getLaunchIntentForPackage(PAQUETE_MERCADOPAGO);
        if (app != null) {
            intentMercadoPago.setValue(app);
        } else {
            mensajeMutable.setValue("No encontré la app de MercadoPago, abro el navegador");
            intentMercadoPago.setValue(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.mercadopago.com.ar/")));
        }
    }

    public void consumirMercadoPago() {
        intentMercadoPago.setValue(null);
    }

    // ── Imagen del comprobante ──

    // Recibe el resultado del selector de galeria y guarda el Uri elegido.
    // Solo acepta imágenes: si eligen un video (u otro archivo) avisa y no lo toma.
    public void recibirFoto(ActivityResult result) {
        if (result.getResultCode() != RESULT_OK || result.getData() == null) return;
        Uri uri = result.getData().getData();
        if (uri == null) return;
        String tipo = getApplication().getContentResolver().getType(uri);
        if (tipo == null || !tipo.startsWith("image/")) {
            mensajeMutable.setValue("El comprobante tiene que ser una imagen (captura o foto). "
                    + "Los videos y otros archivos no se aceptan.");
            return;
        }
        uriMutableLiveData.setValue(uri);
        visibilidadImagen.setValue(View.VISIBLE);
        visibilidadPlaceholder.setValue(View.GONE);
    }

    // Lee la imagen del Uri, la comprime a JPEG y la devuelve como bytes
    private byte[] transformarImagen() {
        try {
            Uri uri = uriMutableLiveData.getValue();
            InputStream inputStream = getApplication().getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();
        } catch (FileNotFoundException ex) {
            mensajeMutable.postValue("Debe ingresar una foto");
            return new byte[]{};
        } catch (Exception ex) {
            mensajeMutable.postValue("Error al procesar la imagen");
            return new byte[]{};
        }
    }

    // ── Subir ──

    // Sube el comprobante de la venta (multipart) y guarda una copia local (RF009)
    // (el Nº de transacción no se pide: la prueba del pago es el comprobante)
    public void subirComprobante() {
        if (venta == null) return;
        Uri uri = uriMutableLiveData.getValue();
        if (uri == null) {
            mensajeMutable.setValue("Elegí la imagen del comprobante primero");
            return;
        }

        byte[] imagen = transformarImagen();
        if (imagen.length == 0) {
            mensajeMutable.setValue("Debe ingresar imagen");
            return;
        }

        botonHabilitado.setValue(false);

        RequestBody requestFile = RequestBody.create(MediaType.parse("image/jpeg"), imagen);
        MultipartBody.Part archivoPart = MultipartBody.Part.createFormData(
                "Archivo", "comprobante.jpg", requestFile);
        // El backend exige MetodoPago (es transferencia por CBU)
        RequestBody metodoPago = RequestBody.create(MediaType.parse("text/plain"), "Transferencia");

        final int ventaId = venta.getId();
        final double monto = venta.getTotal();
        final String fecha = venta.getFecha();
        String token = ApiClient.tokenBearer(getApplication());
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ResponseBody> call = api.subirComprobantePorVenta(token, ventaId, archivoPart, metodoPago);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                botonHabilitado.postValue(true);
                if (response.isSuccessful()) {
                    // Guardar copia local del comprobante (RF009)
                    ComprobanteStorage storage = new ComprobanteStorage(getApplication());
                    storage.guardarCopiaImagen(uri, ventaId);
                    storage.registrar(ventaId, fecha, monto, "EnVerificación");
                    mensajeMutable.postValue("Comprobante subido correctamente");
                    subidoExitoso.postValue(true);
                } else {
                    mensajeMutable.postValue("Error al subir comprobante");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable throwable) {
                botonHabilitado.postValue(true);
                Log.d("ErrorComprobante", "Error al subir comprobante", throwable);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }

    // Se llama después de navegar a Mis Compras (evita que se repita al volver)
    public void consumirSubidoExitoso() {
        subidoExitoso.setValue(null);
    }
}
