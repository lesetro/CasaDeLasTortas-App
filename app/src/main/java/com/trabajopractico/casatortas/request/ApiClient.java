package com.trabajopractico.casatortas.request;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.trabajopractico.casatortas.modelo.ActualizarItemRequest;
import com.trabajopractico.casatortas.modelo.AgregarItemRequest;
import com.trabajopractico.casatortas.modelo.ChangePasswordRequest;
import com.trabajopractico.casatortas.modelo.CrearDisputaRequest;
import com.trabajopractico.casatortas.modelo.CompradorPerfil;
import com.trabajopractico.casatortas.modelo.CrearVentaRequest;
import com.trabajopractico.casatortas.modelo.DatosPlataforma;
import com.trabajopractico.casatortas.modelo.DeviceTokenRequest;
import com.trabajopractico.casatortas.modelo.ImagenTorta;
import com.trabajopractico.casatortas.modelo.ItemCarrito;
import com.trabajopractico.casatortas.modelo.LoginRequest;
import com.trabajopractico.casatortas.modelo.QuitarItemRequest;
import com.trabajopractico.casatortas.modelo.RegisterRequest;
import com.trabajopractico.casatortas.modelo.ResetPasswordRequest;
import com.trabajopractico.casatortas.modelo.Torta;
import com.trabajopractico.casatortas.modelo.User;
import com.trabajopractico.casatortas.modelo.VentaDetalle;
import com.trabajopractico.casatortas.modelo.VentaResumen;

import java.util.ArrayList;
import java.util.List;

import okhttp3.Cookie;
import okhttp3.CookieJar;
import okhttp3.HttpUrl;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public class ApiClient {

    // Se define por tipo de build en app/build.gradle.kts (valores en local.properties):
    //   debug   -> API_URL_DEBUG   (IP de la PC en la red WiFi; en emulador 10.0.2.2)
    //   release -> API_URL_RELEASE (servidor publicado en MonsterASP, https)
    public final static String BASE_URL = com.trabajopractico.casatortas.BuildConfig.API_BASE_URL;

    // Cliente HTTP único (compartido) con un CookieJar en memoria.
    // El carrito del backend es de SESIÓN (cookie), así que la app tiene que
    // guardar y reenviar esa cookie entre llamadas; si no, el carrito sale vacío.
    private static OkHttpClient httpClient;

    private static OkHttpClient getHttpClient() {
        if (httpClient == null) {
            httpClient = new OkHttpClient.Builder()
                    .cookieJar(new CookieJar() {
                        private final List<Cookie> cookies = new ArrayList<>();

                        @Override
                        public void saveFromResponse(@androidx.annotation.NonNull HttpUrl url,
                                                     @androidx.annotation.NonNull List<Cookie> nuevas) {
                            for (Cookie c : nuevas) {
                                // reemplaza la cookie con el mismo nombre (ej. la de sesión)
                                cookies.removeIf(existente -> existente.name().equals(c.name()));
                                cookies.add(c);
                            }
                        }

                        @androidx.annotation.NonNull
                        @Override
                        public List<Cookie> loadForRequest(@androidx.annotation.NonNull HttpUrl url) {
                            return cookies;
                        }
                    })
                    .build();
        }
        return httpClient;
    }

    // Crear el servicio Retrofit + Gson (usa el cliente con cookies)
    public static MiServicioCasaTortas getServicio() {
        Gson gson = new GsonBuilder().setLenient().create();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(getHttpClient())
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
        return retrofit.create(MiServicioCasaTortas.class);
    }

    // Interfaz con todos los endpoints que consume la app del Comprador
    public interface MiServicioCasaTortas {

        // AUTENTICACION

        @POST("api/AuthApi/login")
        Call<LoginResponse> login(@Body LoginRequest body);

        // Login con Google: manda el ID token de Firebase. 200 = igual que login;
        // 404 = no registrado (body GoogleNoRegistrado con email y nombre de Google)
        @POST("api/AuthApi/google")
        Call<LoginResponse> loginGoogle(@Body com.trabajopractico.casatortas.modelo.GoogleLoginRequest body);

        // Registro de comprador (devuelve token + user, igual que login)
        @POST("api/AuthApi/register")
        Call<LoginResponse> register(@Body RegisterRequest body);

        // Recuperar contraseña: el servidor hace que Firebase mande un enlace al correo
        @POST("api/AuthApi/recuperar-password")
        Call<ResponseBody> recuperarPassword(@Body ResetPasswordRequest body);

        @GET("api/AuthApi/me")
        Call<MeResponse> me(@Header("Authorization") String token);

        // TORTAS

        @GET("api/TortaApi/disponibles")
        Call<List<Torta>> getTortasDisponibles();

        @GET("api/TortaApi/search")
        Call<List<Torta>> buscarTortas(@Query("termino") String termino);

        // Filtrar por rango de precio
        @GET("api/TortaApi/precio")
        Call<List<Torta>> buscarPorPrecio(@Query("min") double min, @Query("max") double max);

        @GET("api/TortaApi/categoria/{categoria}")
        Call<List<Torta>> getTortasPorCategoria(@Path("categoria") String categoria);

        @GET("api/TortaApi/{id}/imagenes")
        Call<List<ImagenTorta>> getImagenesTorta(@Path("id") int id);

        // CARRITO

        @GET("api/CarritoApi")
        Call<CarritoResponse> getCarrito(@Header("Authorization") String token);

        @POST("api/CarritoApi/agregar")
        Call<ResponseBody> agregarAlCarrito(@Header("Authorization") String token,
                                            @Body AgregarItemRequest body);

        // Actualizar la cantidad de un ítem ya cargado (el backend asigna, no suma)
        @POST("api/CarritoApi/actualizar")
        Call<ResponseBody> actualizarCantidad(@Header("Authorization") String token,
                                              @Body ActualizarItemRequest body);

        @POST("api/CarritoApi/quitar")
        Call<ResponseBody> quitarItem(@Header("Authorization") String token,
                                      @Body QuitarItemRequest body);

        @POST("api/CarritoApi/vaciar")
        Call<ResponseBody> vaciarCarrito(@Header("Authorization") String token);

        // VENTAS

        @POST("api/VentaApi/crear-desde-carrito")
        Call<CrearVentaResponse> crearVenta(@Header("Authorization") String token,
                                            @Body CrearVentaRequest body);

        // Historial de compras (paginado, filtro por estado opcional)
        @GET("api/VentaApi/mis-compras")
        Call<MisComprasResponse> getMisCompras(@Header("Authorization") String token,
                                               @Query("pagina") int pagina,
                                               @Query("tamanioPagina") int tamanioPagina,
                                               @Query("estado") String estado);

        // Detalle de una venta (para seguimiento del pedido)
        @GET("api/VentaApi/{id}")
        Call<VentaDetalle> getDetalleVenta(@Header("Authorization") String token,
                                           @Path("id") int id);

        // Cancelar un pedido pendiente
        @PATCH("api/VentaApi/{id}/cancelar")
        Call<ResponseBody> cancelarVenta(@Header("Authorization") String token,
                                         @Path("id") int id);

        // Confirmar recepción del pedido (dispara la liberación de fondos)
        @POST("api/VentaApi/{id}/confirmar-recepcion")
        Call<ResponseBody> confirmarRecepcion(@Header("Authorization") String token,
                                              @Path("id") int id);

        // Crear reclamo / disputa (ej: solicitar reembolso/cancelación)
        @POST("api/DisputaApi")
        Call<ResponseBody> crearDisputa(@Header("Authorization") String token,
                                        @Body CrearDisputaRequest body);

        // PERFIL DEL COMPRADOR

        // Traer el comprador completo (para no pisar campos al editar)
        @GET("api/CompradorApi/{id}")
        Call<CompradorPerfil> getComprador(@Header("Authorization") String token,
                                           @Path("id") int compradorId);

        // Guardar cambios del perfil (CompradorUpdateDTO)
        @retrofit2.http.PUT("api/CompradorApi/{id}")
        Call<ResponseBody> actualizarComprador(@Header("Authorization") String token,
                                               @Path("id") int compradorId,
                                               @Body CompradorPerfil body);

        // Subir / cambiar avatar de la persona (multipart). Campo del form: "archivo".
        @Multipart
        @POST("api/PersonaApi/{id}/avatar")
        Call<ResponseBody> subirAvatar(@Header("Authorization") String token,
                                       @Path("id") int personaId,
                                       @Part MultipartBody.Part archivo);

        // Cambiar contraseña (con contraseña actual)
        @retrofit2.http.PUT("api/PersonaApi/{id}/cambiar-password")
        Call<ResponseBody> cambiarPassword(@Header("Authorization") String token,
                                           @Path("id") int personaId,
                                           @Body ChangePasswordRequest body);

        // Registrar el token FCM del dispositivo (el backend lo asocia al usuario del JWT)
        @POST("api/PersonaApi/device-token")
        Call<ResponseBody> registrarDeviceToken(@Header("Authorization") String token,
                                                @Body DeviceTokenRequest body);

        // PAGOS

        // Datos de pago de la plataforma (CBU / alias / titular)
        @GET("api/PagoApi/datos-plataforma")
        Call<DatosPlataforma> getDatosPlataforma(@Header("Authorization") String token);

        // Subir comprobante por VENTA (no por pago): el backend resuelve el pago.
        // Campos del form: Archivo (imagen) + MetodoPago (requerido).
        // El Nº de transacción es opcional en el backend y la app no lo pide (la prueba es el comprobante).
        @Multipart
        @POST("api/PagoApi/venta/{ventaId}/comprobante")
        Call<ResponseBody> subirComprobantePorVenta(@Header("Authorization") String token,
                                                    @Path("ventaId") int ventaId,
                                                    @Part MultipartBody.Part archivo,
                                                    @Part("MetodoPago") RequestBody metodoPago);
    }

    // ── Respuestas envueltas del backend (igual que ResetResponse de Inmobiliaria) ──

    // Login con Google sin cuenta (404): { success:false, registrado:false, email, nombre }
    public static class GoogleNoRegistrado {
        private String email;
        private String nombre;

        public String getEmail() { return email; }
        public String getNombre() { return nombre; }
    }

    // Login: { success, token, user }
    public static class LoginResponse {
        private boolean success;
        private String token;
        private User user;

        public boolean isSuccess() { return success; }
        public String getToken() { return token; }
        public User getUser() { return user; }
    }

    // /me: { success, user }
    public static class MeResponse {
        private boolean success;
        private User user;

        public boolean isSuccess() { return success; }
        public User getUser() { return user; }
    }

    // Carrito: { items, totalItems, subtotal, descuentoTotal, total }
    public static class CarritoResponse {
        private List<ItemCarrito> items;
        private int totalItems;
        private double subtotal;
        private double descuentoTotal;
        private double total;

        public List<ItemCarrito> getItems() { return items; }
        public int getTotalItems() { return totalItems; }
        public double getSubtotal() { return subtotal; }
        public double getDescuentoTotal() { return descuentoTotal; }
        public double getTotal() { return total; }
    }

    // Crear venta: { success, message, ventaId, numeroOrden, total, estado }
    public static class CrearVentaResponse {
        private boolean success;
        private String message;
        private int ventaId;
        private String numeroOrden;
        private double total;
        private String estado;

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public int getVentaId() { return ventaId; }
        public String getNumeroOrden() { return numeroOrden; }
        public double getTotal() { return total; }
        public String getEstado() { return estado; }
    }

    // Historial de compras: { ventas, pagina, tamanioPagina, totalRegistros, totalPaginas }
    public static class MisComprasResponse {
        private List<VentaResumen> ventas;
        private int pagina;
        private int tamanioPagina;
        private int totalRegistros;
        private int totalPaginas;

        public List<VentaResumen> getVentas() { return ventas; }
        public int getPagina() { return pagina; }
        public int getTamanioPagina() { return tamanioPagina; }
        public int getTotalRegistros() { return totalRegistros; }
        public int getTotalPaginas() { return totalPaginas; }
    }

    // ── SharedPreferences (datos.xml): token JWT + rol ──

    private static final String SP_FILE = "datos.xml";
    private static final String SP_KEY_TOKEN = "token";
    private static final String SP_KEY_ROL = "rol";

    public static void guardarToken(Context context, String token) {
        context.getSharedPreferences(SP_FILE, Context.MODE_PRIVATE)
                .edit().putString(SP_KEY_TOKEN, token).apply();
    }

    public static String recuperarToken(Context context) {
        return context.getSharedPreferences(SP_FILE, Context.MODE_PRIVATE)
                .getString(SP_KEY_TOKEN, null);
    }

    public static String tokenBearer(Context context) {
        String t = recuperarToken(context);
        return t == null ? null : "Bearer " + t;
    }

    public static void borrarToken(Context context) {
        context.getSharedPreferences(SP_FILE, Context.MODE_PRIVATE)
                .edit().remove(SP_KEY_TOKEN).remove(SP_KEY_ROL).apply();
    }

    public static void guardarRol(Context context, String rol) {
        context.getSharedPreferences(SP_FILE, Context.MODE_PRIVATE)
                .edit().putString(SP_KEY_ROL, rol).apply();
    }

    public static String recuperarRol(Context context) {
        return context.getSharedPreferences(SP_FILE, Context.MODE_PRIVATE)
                .getString(SP_KEY_ROL, null);
    }
}
