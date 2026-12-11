package com.trabajopractico.casatortas.ui.login;

import android.app.Application;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.credentials.Credential;
import androidx.credentials.CustomCredential;
import androidx.credentials.exceptions.GetCredentialCancellationException;
import androidx.credentials.exceptions.GetCredentialException;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.gson.Gson;
import com.trabajopractico.casatortas.R;
import com.trabajopractico.casatortas.modelo.GoogleLoginRequest;
import com.google.firebase.auth.FirebaseUser;
import com.trabajopractico.casatortas.modelo.LoginRequest;
import com.trabajopractico.casatortas.request.ApiClient;
import com.trabajopractico.casatortas.ui.util.BiometriaHelper;
import com.trabajopractico.casatortas.ui.util.Validaciones;
import com.trabajopractico.casatortas.ui.util.DetectorSacudida;
import com.trabajopractico.casatortas.ui.util.Evento;

import android.security.keystore.KeyPermanentlyInvalidatedException;

import javax.crypto.Cipher;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginViewModel extends AndroidViewModel {

    private MutableLiveData<String> mensaje;
    private MutableLiveData<String> rolUsuario;
    private MutableLiveData<Boolean> botonHabilitado;
    private MutableLiveData<Integer> visibilidadCarga;
    private MutableLiveData<Integer> textoBoton;
    private MutableLiveData<Cipher> pedirHuella;
    private MutableLiveData<Boolean> limpiarCampos;

    // ── Huella ──
    // huellaActivada: muestra/oculta el ingreso con huella (solo si hay datos guardados)
    private MutableLiveData<Boolean> huellaActivada;
    private boolean ingresoPorHuella = false;

    // ── Google ──
    // registroGoogle: el email de Google no tiene cuenta → {email, nombre} para precargar el registro
    private MutableLiveData<String[]> registroGoogle;

    // Firebase solo se usa para confirmar que el correo está verificado
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    public LoginViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<String> getMensaje() {
        if (mensaje == null) {
            mensaje = new Evento<>();
        }
        return mensaje;
    }

    public LiveData<String> getRolUsuario() {
        if (rolUsuario == null) {
            rolUsuario = new Evento<>();
        }
        return rolUsuario;
    }

    // El botón Ingresar se deshabilita mientras se espera al servidor
    public LiveData<Boolean> getBotonHabilitado() {
        if (botonHabilitado == null) {
            botonHabilitado = new MutableLiveData<>(true);
        }
        return botonHabilitado;
    }

    public LiveData<Integer> getVisibilidadCarga() {
        if (visibilidadCarga == null) {
            visibilidadCarga = new MutableLiveData<>(View.GONE);
        }
        return visibilidadCarga;
    }

    private void cargando(boolean si) {
        botonHabilitado.postValue(!si);
        visibilidadCarga.postValue(si ? View.VISIBLE : View.GONE);
    }

    // Texto del botón: "INGRESAR CON HUELLA" (campos vacíos y huella guardada) o "INGRESAR"
    public LiveData<Integer> getTextoBoton() {
        if (textoBoton == null) {
            textoBoton = new MutableLiveData<>(R.string.login);
        }
        return textoBoton;
    }

    // Cipher listo para pedir la huella (evento: se entrega una sola vez)
    public LiveData<Cipher> getPedirHuella() {
        if (pedirHuella == null) {
            pedirHuella = new Evento<>();
        }
        return pedirHuella;
    }

    // true = limpiar los campos (evento por sacudir el celular)
    public LiveData<Boolean> getLimpiarCampos() {
        if (limpiarCampos == null) {
            limpiarCampos = new Evento<>();
        }
        return limpiarCampos;
    }

    // Al abrir la pantalla por primera vez: si hay huella guardada, se pide directamente
    public void alIniciar(boolean primeraVez) {
        actualizarTextoBoton("", "");
        if (primeraVez && Boolean.TRUE.equals(getHuellaActivada().getValue())) {
            prepararHuella();
        }
    }

    // Cada vez que cambia lo escrito, se recalcula el texto del botón.
    // Con los campos vacíos siempre se ofrece la huella (aunque todavía no esté lista).
    public void actualizarTextoBoton(String email, String password) {
        textoBoton.setValue(camposVacios(email, password) ? R.string.ingresar_con_huella : R.string.login);
    }

    // Botón INGRESAR: con los campos vacíos intenta la huella; si no, la contraseña
    public void presionarIngresar(String email, String password) {
        if (!camposVacios(email, password)) {
            login(email.trim(), password);
        } else if (Boolean.TRUE.equals(getHuellaActivada().getValue())) {
            prepararHuella();
        } else if (BiometriaHelper.disponible(getApplication())) {
            // La huella se guarda sola en el primer ingreso con contraseña
            mensaje.setValue("Para usar la huella, ingresá primero con tu contraseña");
        } else {
            mensaje.setValue("Este celular no tiene una huella configurada");
        }
    }

    private void prepararHuella() {
        Cipher cipher = cipherParaIngresarConHuella();
        if (cipher != null) pedirHuella.setValue(cipher); // si es null, ya se avisó el motivo
    }

    // ── Sacudida del celular ── la vista pasa los valores del acelerómetro y el VM decide
    private final DetectorSacudida detectorSacudida = new DetectorSacudida();

    public void alMoverse(float x, float y, float z) {
        if (detectorSacudida.esSacudida(x, y, z)) alSacudir();
    }

    // El celular se sacudió: limpiar los campos
    private void alSacudir() {
        limpiarCampos.setValue(true);
        mensaje.setValue("Campos limpiados");
    }

    // Llegó la respuesta del selector de cuentas: solo sirve si es una credencial de Google
    public void credencialGoogleRecibida(Credential credencial) {
        if (credencial instanceof CustomCredential
                && GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(credencial.getType())) {
            GoogleIdTokenCredential google = GoogleIdTokenCredential.createFrom(
                    ((CustomCredential) credencial).getData());
            loginConGoogle(google.getIdToken());
        } else {
            googleFallo(false);
        }
    }

    // El selector de cuentas devolvió un error: si el usuario lo canceló no se avisa nada
    public void errorGoogle(GetCredentialException e) {
        googleFallo(e instanceof GetCredentialCancellationException);
    }

    // El ingreso con Google falló antes de llegar al servidor (si el usuario canceló, no se avisa)
    private void googleFallo(boolean cancelado) {
        if (!cancelado) mensaje.setValue("No se pudo ingresar con Google");
    }

    public LiveData<Boolean> getHuellaActivada() {
        if (huellaActivada == null) {
            huellaActivada = new MutableLiveData<>();
            huellaActivada.setValue(BiometriaHelper.disponible(getApplication())
                    && BiometriaHelper.estaActivada(getApplication()));
        }
        return huellaActivada;
    }

    public LiveData<String[]> getRegistroGoogle() {
        if (registroGoogle == null) {
            registroGoogle = new Evento<>();
        }
        return registroGoogle;
    }

    // Sin nada escrito, el botón es de huella
    private boolean camposVacios(String email, String password) {
        return Validaciones.vacio(email) && Validaciones.vacio(password);
    }

    public void login(String email, String password) {
        if (Validaciones.vacio(email) || Validaciones.vacio(password)) {
            mensaje.setValue("Por favor, completá todos los campos");
            return;
        }
        if (!Validaciones.emailValido(email)) {
            mensaje.setValue("Ingresá un email válido (ej: nombre@correo.com)");
            return;
        }
        cargando(true);

        // 1) Preguntamos a Firebase si el correo está verificado.
        //    Si el usuario no tiene cuenta en Firebase (ej. usuarios viejos creados por la web),
        //    el signIn falla y entramos directo al backend (no los bloqueamos).
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful() && auth.getCurrentUser() != null) {
                FirebaseUser u = auth.getCurrentUser();
                // reload() + getIdToken(true) FUERZA traer el estado real del servidor.
                // Sin el getIdToken(true), isEmailVerified() puede quedar en un valor viejo
                // cacheado (=false) aunque el correo YA esté verificado en Firebase.
                u.reload().addOnCompleteListener(r ->
                        u.getIdToken(true).addOnCompleteListener(t -> {
                            FirebaseUser fresh = auth.getCurrentUser();
                            boolean verificado = fresh != null && fresh.isEmailVerified();
                            Log.d("LOGIN", "Firebase emailVerified=" + verificado + " (" + email + ")");
                            if (verificado) {
                                auth.signOut(); // no mantenemos sesión de Firebase abierta
                                loginBackend(email, password);
                            } else {
                                // De verdad sin verificar → reenviamos el mail y avisamos
                                if (fresh != null) fresh.sendEmailVerification();
                                auth.signOut();
                                ingresoPorHuella = false;
                                cargando(false);
                                mensaje.postValue("Tu correo figura sin verificar. Te reenviamos el mail de verificación a "
                                        + email + ". Verificalo y reintentá.");
                            }
                        }));
            } else {
                // Sin cuenta en Firebase (usuario web) o no coincide → login normal al backend
                loginBackend(email, password);
            }
        });
    }

    // 2) Login real contra tu servidor (devuelve el JWT)
    private void loginBackend(String email, String password) {
        LoginRequest body = new LoginRequest(email, password);
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ApiClient.LoginResponse> call = api.login(body);

        call.enqueue(new Callback<ApiClient.LoginResponse>() {
            @Override
            public void onResponse(Call<ApiClient.LoginResponse> call, Response<ApiClient.LoginResponse> response) {
                cargando(false);
                if (response.isSuccessful() && response.body() != null) {
                    ApiClient.LoginResponse resp = response.body();
                    if (resp.isSuccess() && resp.getToken() != null) {
                        ApiClient.guardarToken(getApplication(), resp.getToken());
                        ApiClient.guardarRol(getApplication(), resp.getUser().getRol());
                        Log.d("LOGIN", "Login OK - rol: " + resp.getUser().getRol());
                        despuesDelLogin(email, password, resp.getUser().getRol());
                    } else {
                        errorDeCredenciales();
                    }
                } else {
                    Log.d("LOGIN", "Error: " + response.code() + " " + response.message());
                    errorDeCredenciales();
                }
            }

            @Override
            public void onFailure(Call<ApiClient.LoginResponse> call, Throwable t) {
                cargando(false);
                ingresoPorHuella = false;
                mensaje.postValue("Error de conexión: " + t.getMessage());
                Log.e("LOGIN", "Fallo: " + t.getMessage());
            }
        });
    }

    // ==================== HUELLA ====================

    // Login OK. Si fue con contraseña y el celular tiene huella, se guarda cifrada
    // (sin preguntar) para que la próxima vez aparezca el ingreso con huella.
    private void despuesDelLogin(String email, String password, String rol) {
        if (!ingresoPorHuella && BiometriaHelper.disponible(getApplication())) {
            try {
                BiometriaHelper.guardar(getApplication(), email, password);
            } catch (Exception e) {
                Log.e("LOGIN", "No se pudo guardar la huella", e);
            }
        }
        ingresoPorHuella = false;
        entrar(rol);
    }

    // Solo se entra a la app si el servidor devolvió un rol (la vista ya no lo pregunta)
    private void entrar(String rol) {
        if (rol != null && !rol.isEmpty()) rolUsuario.postValue(rol);
    }

    private void errorDeCredenciales() {
        if (ingresoPorHuella) {
            // La contraseña guardada ya no sirve (se cambió desde la web o se recuperó)
            ingresoPorHuella = false;
            BiometriaHelper.desactivar(getApplication());
            huellaActivada.postValue(false);
            mensaje.postValue("Tu contraseña cambió. Ingresá con la nueva.");
        } else {
            mensaje.postValue("Email o contraseña incorrectos");
        }
    }

    // Cipher que la Activity le pasa al BiometricPrompt para INGRESAR con huella
    private Cipher cipherParaIngresarConHuella() {
        try {
            return BiometriaHelper.cipherParaDescifrar();
        } catch (KeyPermanentlyInvalidatedException e) {
            // Se registró una huella nueva en el celular: por seguridad se borra
            BiometriaHelper.desactivar(getApplication());
            huellaActivada.setValue(false);
            mensaje.setValue("Se registró una huella nueva en el celular. Ingresá con tu contraseña.");
            return null;
        } catch (Exception e) {
            Log.e("LOGIN", "No se pudo preparar la huella", e);
            BiometriaHelper.desactivar(getApplication());
            huellaActivada.setValue(false);
            mensaje.setValue("No se pudo usar la huella. Ingresá con tu contraseña.");
            return null;
        }
    }

    // Huella confirmada: se descifra la contraseña y se hace el login normal
    public void loginConHuella(Cipher cipherAutenticado) {
        try {
            String email = BiometriaHelper.emailGuardado(getApplication());
            String password = BiometriaHelper.leerPassword(getApplication(), cipherAutenticado);
            ingresoPorHuella = true;
            login(email, password);
        } catch (Exception e) {
            Log.e("LOGIN", "Error leyendo la huella", e);
            BiometriaHelper.desactivar(getApplication());
            huellaActivada.setValue(false);
            mensaje.setValue("No se pudo usar la huella. Ingresá con tu contraseña.");
        }
    }

    // ==================== GOOGLE ====================

    // La Activity obtiene el token de Google (Credential Manager) y lo manda acá.
    // 1) Firebase valida la cuenta de Google  2) el servidor verifica el token de Firebase
    //    y devuelve el JWT (igual que el login normal).
    public void loginConGoogle(String googleIdToken) {
        cargando(true);
        AuthCredential credencial = GoogleAuthProvider.getCredential(googleIdToken, null);
        auth.signInWithCredential(credencial).addOnCompleteListener(task -> {
            if (!task.isSuccessful() || auth.getCurrentUser() == null) {
                cargando(false);
                Log.e("LOGIN", "Firebase rechazó la cuenta de Google", task.getException());
                mensaje.postValue("No se pudo ingresar con Google");
                return;
            }
            auth.getCurrentUser().getIdToken(true).addOnCompleteListener(t -> {
                auth.signOut(); // no mantenemos sesión de Firebase abierta
                if (!t.isSuccessful() || t.getResult() == null || t.getResult().getToken() == null) {
                    cargando(false);
                    mensaje.postValue("No se pudo ingresar con Google");
                    return;
                }
                loginGoogleBackend(t.getResult().getToken());
            });
        });
    }

    private void loginGoogleBackend(String firebaseIdToken) {
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ApiClient.LoginResponse> call = api.loginGoogle(new GoogleLoginRequest(firebaseIdToken));

        call.enqueue(new Callback<ApiClient.LoginResponse>() {
            @Override
            public void onResponse(Call<ApiClient.LoginResponse> call, Response<ApiClient.LoginResponse> response) {
                cargando(false);
                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getToken() != null) {
                    ApiClient.LoginResponse resp = response.body();
                    ApiClient.guardarToken(getApplication(), resp.getToken());
                    ApiClient.guardarRol(getApplication(), resp.getUser().getRol());
                    Log.d("LOGIN", "Login con Google OK - rol: " + resp.getUser().getRol());
                    entrar(resp.getUser().getRol());
                } else if (response.code() == 404) {
                    // Cuenta de Google sin registrar → ir al registro con los datos precargados
                    String email = "", nombre = "";
                    try {
                        ApiClient.GoogleNoRegistrado datos = new Gson().fromJson(
                                response.errorBody().charStream(), ApiClient.GoogleNoRegistrado.class);
                        if (datos != null) {
                            email = datos.getEmail() != null ? datos.getEmail() : "";
                            nombre = datos.getNombre() != null ? datos.getNombre() : "";
                        }
                    } catch (Exception e) {
                        Log.e("LOGIN", "No se pudo leer la respuesta de Google", e);
                    }
                    mensaje.postValue("Completá tus datos para crear la cuenta");
                    registroGoogle.postValue(new String[]{email, nombre});
                } else if (response.code() == 503) {
                    mensaje.postValue("El ingreso con Google no está disponible por el momento");
                } else {
                    Log.d("LOGIN", "Google error: " + response.code());
                    mensaje.postValue("No se pudo ingresar con Google");
                }
            }

            @Override
            public void onFailure(Call<ApiClient.LoginResponse> call, Throwable t) {
                cargando(false);
                mensaje.postValue("Error de conexión: " + t.getMessage());
                Log.e("LOGIN", "Fallo Google: " + t.getMessage());
            }
        });
    }
}
