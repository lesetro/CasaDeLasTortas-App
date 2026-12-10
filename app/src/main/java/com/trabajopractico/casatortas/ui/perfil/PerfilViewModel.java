package com.trabajopractico.casatortas.ui.perfil;

import static android.app.Activity.RESULT_OK;

import android.app.Application;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Log;

import androidx.activity.result.ActivityResult;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trabajopractico.casatortas.modelo.CompradorPerfil;
import com.trabajopractico.casatortas.modelo.User;
import com.trabajopractico.casatortas.request.ApiClient;
import com.trabajopractico.casatortas.ui.util.Evento;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PerfilViewModel extends AndroidViewModel {

    private MutableLiveData<User> usuarioMutable;
    private MutableLiveData<CompradorPerfil> compradorMutable;
    private MutableLiveData<String> mensajeMutable;
    // Lo que muestra el círculo del avatar: la URL del servidor o la foto recién elegida (Uri)
    private MutableLiveData<Object> avatarMutable;

    private CompradorPerfil compradorActual; // se trae completo para no pisar campos al editar
    private int compradorId;
    private int personaId;
    private Uri avatarPendiente;             // foto elegida, se sube recién al tocar Guardar

    public PerfilViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<Object> getAvatar() {
        if (avatarMutable == null) avatarMutable = new MutableLiveData<>();
        return avatarMutable;
    }

    // Recibe el resultado del selector de galería (igual que recibirFoto de Inmobiliaria).
    // Solo previsualiza: la foto se sube recién al tocar "Guardar cambios".
    public void recibirFoto(ActivityResult result) {
        if (result.getResultCode() != RESULT_OK || result.getData() == null) return;
        Uri uri = result.getData().getData();
        if (uri == null) return;
        avatarPendiente = uri;
        avatarMutable.setValue(uri);
        mensajeMutable.setValue("Tocá \"Guardar cambios\" para aplicar la foto");
    }

    // El avatar puede venir como URL completa o como ruta relativa del servidor
    private static String urlCompleta(String avatar) {
        if (avatar == null || avatar.trim().isEmpty()) return null;
        return avatar.startsWith("http") ? avatar
                : ApiClient.BASE_URL + (avatar.startsWith("/") ? avatar.substring(1) : avatar);
    }

    public LiveData<User> getUsuario() {
        if (usuarioMutable == null) usuarioMutable = new MutableLiveData<>();
        return usuarioMutable;
    }

    public LiveData<CompradorPerfil> getComprador() {
        if (compradorMutable == null) compradorMutable = new MutableLiveData<>();
        return compradorMutable;
    }

    public LiveData<String> getMensaje() {
        if (mensajeMutable == null) mensajeMutable = new Evento<>();
        return mensajeMutable;
    }

    // Obtiene el perfil del comprador logueado (el back lo deduce del token)
    public void obtenerPerfil() {
        String token = ApiClient.tokenBearer(getApplication());
        ApiClient.getServicio().me(token).enqueue(new Callback<ApiClient.MeResponse>() {
            @Override
            public void onResponse(Call<ApiClient.MeResponse> call, Response<ApiClient.MeResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getUser() != null) {
                    User user = response.body().getUser();
                    personaId = user.getId();
                    usuarioMutable.postValue(user);
                    // El avatar del servidor solo se muestra si no hay una foto nueva sin guardar
                    if (avatarPendiente == null) avatarMutable.postValue(urlCompleta(user.getAvatar()));
                    // Si es comprador, cargamos sus datos editables
                    if (user.getRolData() != null && user.getRolData().getCompradorId() > 0) {
                        compradorId = user.getRolData().getCompradorId();
                        cargarCompradorCompleto();
                    }
                } else {
                    mensajeMutable.postValue("No se obtuvo el perfil");
                }
            }

            @Override
            public void onFailure(Call<ApiClient.MeResponse> call, Throwable t) {
                Log.d("ErrorPerfil", "Error al obtener perfil", t);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }

    private void cargarCompradorCompleto() {
        String token = ApiClient.tokenBearer(getApplication());
        ApiClient.getServicio().getComprador(token, compradorId)
                .enqueue(new Callback<CompradorPerfil>() {
                    @Override
                    public void onResponse(Call<CompradorPerfil> call, Response<CompradorPerfil> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            compradorActual = response.body();
                            compradorMutable.postValue(compradorActual); // para prefiltrar los campos editables
                        }
                    }

                    @Override
                    public void onFailure(Call<CompradorPerfil> call, Throwable t) {
                        Log.d("ErrorPerfil", "Error comprador", t);
                    }
                });
    }

    // Sube la foto de avatar (multipart) y refresca el perfil. Privado: se dispara
    // desde guardarPerfil cuando el usuario eligió una imagen nueva.
    private void subirAvatar(int personaId, Uri uri) {
        byte[] imagen = transformarImagen(uri);
        if (imagen.length == 0) {
            mensajeMutable.postValue("Perfil guardado, pero no se pudo leer la imagen");
            obtenerPerfil();
            return;
        }
        RequestBody requestFile = RequestBody.create(MediaType.parse("image/jpeg"), imagen);
        MultipartBody.Part archivoPart = MultipartBody.Part.createFormData(
                "archivo", "avatar.jpg", requestFile);

        String token = ApiClient.tokenBearer(getApplication());
        ApiClient.getServicio().subirAvatar(token, personaId, archivoPart)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        if (response.isSuccessful()) {
                            mensajeMutable.postValue("Perfil y foto actualizados");
                        } else {
                            mensajeMutable.postValue("Perfil guardado, pero la foto falló (código " + response.code() + ")");
                        }
                        obtenerPerfil(); // refresca avatar + datos
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        Log.d("ErrorPerfil", "Error al subir avatar", t);
                        mensajeMutable.postValue("Perfil guardado, pero la foto no se subió (sin conexión)");
                        obtenerPerfil();
                    }
                });
    }

    // Lee la imagen del Uri y la comprime a JPEG (igual que en el comprobante)
    private byte[] transformarImagen(Uri uri) {
        try {
            InputStream inputStream = getApplication().getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, bos);
            return bos.toByteArray();
        } catch (Exception ex) {
            Log.d("ErrorPerfil", "Error al procesar la imagen", ex);
            return new byte[]{};
        }
    }

    // Guarda teléfono / dirección / ciudad (y la foto si se eligió una) al tocar "Guardar".
    public void guardarPerfil(String telefono, String direccion, String ciudad) {
        final Uri avatarUri = avatarPendiente;
        if (compradorId <= 0 || compradorActual == null) {
            mensajeMutable.setValue("No se pudo cargar tu perfil para editar");
            return;
        }
        if (!com.trabajopractico.casatortas.ui.util.Validaciones.vacio(telefono)
                && !com.trabajopractico.casatortas.ui.util.Validaciones.telefonoValido(telefono)) {
            mensajeMutable.setValue("El teléfono no es válido (solo números, 6 a 20 dígitos)");
            return;
        }
        compradorActual.setTelefono(telefono.trim());
        compradorActual.setDireccion(direccion.trim());
        compradorActual.setCiudad(ciudad.trim());

        String token = ApiClient.tokenBearer(getApplication());
        ApiClient.getServicio().actualizarComprador(token, compradorId, compradorActual)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        if (response.isSuccessful()) {
                            avatarPendiente = null; // ya no queda una foto pendiente
                            // Si eligió una foto nueva, recién ahora la subimos
                            if (avatarUri != null) {
                                subirAvatar(personaId, avatarUri);
                            } else {
                                mensajeMutable.postValue("Perfil actualizado");
                                obtenerPerfil(); // refresca los datos guardados
                            }
                        } else {
                            mensajeMutable.postValue("No se pudo guardar (código " + response.code() + ")");
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        Log.d("ErrorPerfil", "Error al guardar", t);
                        mensajeMutable.postValue("Error de conexión");
                    }
                });
    }
}
