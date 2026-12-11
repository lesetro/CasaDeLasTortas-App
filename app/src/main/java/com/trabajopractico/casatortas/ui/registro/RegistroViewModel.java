package com.trabajopractico.casatortas.ui.registro;

import android.app.Application;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.trabajopractico.casatortas.modelo.RegisterRequest;
import com.trabajopractico.casatortas.request.ApiClient;
import com.trabajopractico.casatortas.ui.util.BiometriaHelper;
import com.trabajopractico.casatortas.ui.util.Validaciones;
import com.trabajopractico.casatortas.ui.util.Evento;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegistroViewModel extends AndroidViewModel {

    private MutableLiveData<String> mensaje;
    private MutableLiveData<Boolean> registroExitoso; // true → ir al login
    private MutableLiveData<Boolean> botonHabilitado;
    private MutableLiveData<Integer> visibilidadCarga;

    // Firebase solo crea el usuario y manda el mail de verificación (no guarda datos del negocio)
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    private String pNombre, pEmail, pTelefono, pDni, pPassword;

    // Registro con Google: el correo ya está verificado por Google y la cuenta ya existe
    // en Firebase (proveedor Google), así que se registra directo en el servidor y se entra.
    private boolean modoGoogle = false;
    private MutableLiveData<String> ingresoDirecto; // rol → la Activity abre MainActivity
    private MutableLiveData<String> emailGoogle, nombreGoogle;
    private MutableLiveData<Boolean> emailEditable;

    public RegistroViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<String> getMensaje() {
        if (mensaje == null) mensaje = new Evento<>();
        return mensaje;
    }

    public LiveData<Boolean> getRegistroExitoso() {
        if (registroExitoso == null) registroExitoso = new Evento<>();
        return registroExitoso;
    }

    public LiveData<String> getIngresoDirecto() {
        if (ingresoDirecto == null) ingresoDirecto = new Evento<>();
        return ingresoDirecto;
    }

    // Datos que vienen de Google para precargar el formulario
    public LiveData<String> getEmailGoogle() {
        if (emailGoogle == null) emailGoogle = new MutableLiveData<>();
        return emailGoogle;
    }

    public LiveData<String> getNombreGoogle() {
        if (nombreGoogle == null) nombreGoogle = new MutableLiveData<>();
        return nombreGoogle;
    }

    // En modo Google el email viene fijo (no se puede editar)
    public LiveData<Boolean> getEmailEditable() {
        if (emailEditable == null) emailEditable = new MutableLiveData<>(true);
        return emailEditable;
    }

    // Lee los datos de la cuenta de Google que manda el login (si los hay) y activa el modo Google
    public void cargarDatosGoogle(String email, String nombre, boolean primeraVez) {
        if (email == null || email.isEmpty()) return;
        modoGoogle = true;
        emailGoogle.setValue(email);
        emailEditable.setValue(false);
        if (primeraVez) nombreGoogle.setValue(nombre); // al girar la pantalla no se pisa lo escrito
    }

    // El botón se deshabilita mientras se espera al servidor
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

    public void registrar(String nombre, String email, String telefono, String dni, String password) {
        nombre = nombre.trim();
        email = email.trim();
        telefono = telefono.trim();
        dni = dni.trim();
        if (Validaciones.vacio(nombre) || Validaciones.vacio(email) || Validaciones.vacio(password)) {
            mensaje.setValue("Completá nombre, email y contraseña");
            return;
        }
        if (!Validaciones.nombreValido(nombre)) {
            mensaje.setValue("El nombre debe tener al menos 3 letras (sin números)");
            return;
        }
        // El backend exige apellido: se pide "Nombre y apellido" en un solo campo
        if (!nombre.trim().contains(" ")) {
            mensaje.setValue("Ingresá tu nombre y apellido");
            return;
        }
        if (!Validaciones.emailValido(email)) {
            mensaje.setValue("Ingresá un email válido (ej: nombre@correo.com)");
            return;
        }
        if (Validaciones.vacio(dni) || !Validaciones.dniValido(dni)) {
            mensaje.setValue("Ingresá un DNI válido (7 u 8 dígitos, sin puntos)");
            return;
        }
        if (!Validaciones.vacio(telefono) && !Validaciones.telefonoValido(telefono)) {
            mensaje.setValue("El teléfono no es válido (solo números, 6 a 20 dígitos)");
            return;
        }
        if (!Validaciones.passwordValida(password)) {
            mensaje.setValue("La contraseña debe tener al menos 6 caracteres");
            return;
        }
        pNombre = nombre; pEmail = email; pTelefono = telefono; pDni = dni; pPassword = password;
        cargando(true);

        if (modoGoogle) {
            registrarEnBackend();
            return;
        }

        // 1) Crear usuario en Firebase + mandar mail de verificación
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                FirebaseUser u = auth.getCurrentUser();
                if (u != null) u.sendEmailVerification();
                auth.signOut(); // no dejamos sesión de Firebase abierta
                registrarEnBackend();
            } else if (task.getException() instanceof FirebaseAuthUserCollisionException) {
                // El mail ya existe en Firebase (lo registró antes): igual aseguramos el backend
                registrarEnBackend();
            } else {
                cargando(false);
                Exception ex = task.getException();
                Log.e("RegistroFirebase", "createUser falló", ex);
                mensaje.postValue("No se pudo registrar: " + (ex != null ? ex.getMessage() : ""));
            }
        });
    }

    // 2) Registra los datos en el servidor (queda guardado ahí; nada en el celu)
    private void registrarEnBackend() {
        RegisterRequest body = new RegisterRequest(pNombre, pEmail, pTelefono, pDni, pPassword);
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ApiClient.LoginResponse> call = api.register(body);

        call.enqueue(new Callback<ApiClient.LoginResponse>() {
            @Override
            public void onResponse(Call<ApiClient.LoginResponse> call, Response<ApiClient.LoginResponse> response) {
                cargando(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    if (modoGoogle && response.body().getToken() != null) {
                        // El registro devuelve token + user (igual que el login): se entra directo
                        ApiClient.guardarToken(getApplication(), response.body().getToken());
                        ApiClient.guardarRol(getApplication(), response.body().getUser().getRol());
                        // Igual que tras un login con contraseña: queda lista la huella
                        if (BiometriaHelper.disponible(getApplication())) {
                            try {
                                BiometriaHelper.guardar(getApplication(), pEmail, pPassword);
                            } catch (Exception e) {
                                Log.e("Registro", "No se pudo guardar la huella", e);
                            }
                        }
                        mensaje.postValue("¡Bienvenido/a! Tu cuenta quedó creada.");
                        // Solo se entra si el servidor devolvió un rol (la vista ya no lo pregunta)
                        String rol = response.body().getUser().getRol();
                        if (rol != null && !rol.isEmpty()) ingresoDirecto.postValue(rol);
                        return;
                    }
                    mensaje.postValue("¡Listo! Te enviamos un mail de verificación. Confirmalo e ingresá.");
                    registroExitoso.postValue(true); // → ir al login
                } else {
                    mensaje.postValue("No se pudo registrar (¿el email ya está en uso?)");
                }
            }

            @Override
            public void onFailure(Call<ApiClient.LoginResponse> call, Throwable t) {
                cargando(false);
                Log.d("ErrorRegistro", "Error al registrar", t);
                mensaje.postValue("Error de conexión");
            }
        });
    }
}
