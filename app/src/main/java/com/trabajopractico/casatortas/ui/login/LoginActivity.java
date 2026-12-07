package com.trabajopractico.casatortas.ui.login;

import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import android.os.CancellationSignal;

import androidx.annotation.NonNull;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialCancellationException;
import androidx.credentials.exceptions.GetCredentialException;

import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.trabajopractico.casatortas.R;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Observer;

import javax.crypto.Cipher;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.trabajopractico.casatortas.MainActivity;
import com.trabajopractico.casatortas.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity implements SensorEventListener {

    private static final String TAG = "LoginActivity";
    private static final float UMBRAL_SHAKE = 12.0f;

    private ActivityLoginBinding binding;
    private LoginViewModel vm;

    private SensorManager sensorManager;
    private Sensor acelerometro;
    private long ultimoShake = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        vm = new ViewModelProvider(this).get(LoginViewModel.class);

        // Foto de torta en el header (el degradado queda de fondo como placeholder)
        Glide.with(this)
                .load("https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=800")
                .centerCrop()
                .into(binding.ivHeaderFondo);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        vm.getMensaje().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String msg) {
                if (msg != null && !msg.isEmpty()) {
                    Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Login exitoso del Comprador → entra a MainActivity
        vm.getRolUsuario().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String rol) {
                if (rol != null && !rol.isEmpty()) {
                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    intent.putExtra("rol", rol);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }
            }
        });

        vm.getBotonHabilitado().observe(this, habilitado -> binding.btnLogin.setEnabled(habilitado));
        vm.getVisibilidadCarga().observe(this, visibilidad -> binding.progressBar.setVisibility(visibilidad));

        // Un solo botón: el VM decide si ingresa con huella o con email y contraseña
        binding.btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                vm.presionarIngresar(
                        binding.etEmail.getText().toString(),
                        binding.etPassword.getText().toString());
            }
        });

        // ── Huella ──
        // Texto del botón ("INGRESAR CON HUELLA" / "INGRESAR"): lo decide el VM según lo escrito
        vm.getTextoBoton().observe(this, textoRes -> binding.btnLogin.setText(textoRes));
        TextWatcher alEscribir = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                vm.actualizarTextoBoton(
                        binding.etEmail.getText().toString(),
                        binding.etPassword.getText().toString());
            }
        };
        binding.etEmail.addTextChangedListener(alEscribir);
        binding.etPassword.addTextChangedListener(alEscribir);

        // ── Google ──
        binding.btnGoogle.setOnClickListener(v -> ingresarConGoogle());

        // Cuenta de Google sin registrar → registro con email y nombre precargados
        vm.getRegistroGoogle().observe(this, datos -> {
            if (datos == null) return;
            Intent intent = new Intent(LoginActivity.this,
                    com.trabajopractico.casatortas.ui.registro.RegistroActivity.class);
            intent.putExtra(com.trabajopractico.casatortas.ui.registro.RegistroActivity.EXTRA_GOOGLE_EMAIL, datos[0]);
            intent.putExtra(com.trabajopractico.casatortas.ui.registro.RegistroActivity.EXTRA_GOOGLE_NOMBRE, datos[1]);
            startActivity(intent);
            vm.registroGoogleAbierto();
        });

        // El VM pide la huella (con el Cipher listo): la vista abre el lector del sistema
        vm.getPedirHuella().observe(this, cipher -> {
            if (cipher == null) return;
            vm.consumirPedirHuella();
            mostrarHuella("Ingresá con tu huella", cipher, new BiometricPrompt.AuthenticationCallback() {
                @Override
                public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                    vm.loginConHuella(result.getCryptoObject().getCipher());
                }
            });
        });

        // Sacudir el celular: el VM avisa que hay que limpiar los campos
        vm.getLimpiarCampos().observe(this, limpiar -> {
            if (limpiar == null) return;
            binding.etEmail.setText("");
            binding.etPassword.setText("");
            vm.consumirLimpiarCampos();
        });

        // Al abrir el login por primera vez: si hay huella guardada, el VM la pide sola
        vm.alIniciar(savedInstanceState == null);

        // Crear cuenta → pantalla de registro
        binding.btnCrearCuenta.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this,
                        com.trabajopractico.casatortas.ui.registro.RegistroActivity.class)));

        // ¿Olvidaste tu contraseña? → pantalla de recuperación
        binding.tvOlvidePassword.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this,
                        com.trabajopractico.casatortas.ui.recuperar.RecuperarPasswordActivity.class)));
    }

    // ==================== GOOGLE ====================

    // Abre el selector de cuentas de Google del celular (Credential Manager).
    // El token obtenido se le pasa al ViewModel, que hace el login.
    private void ingresarConGoogle() {
        GetSignInWithGoogleOption opcion = new GetSignInWithGoogleOption.Builder(
                getString(R.string.default_web_client_id)).build();
        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(opcion)
                .build();

        CredentialManager.create(this).getCredentialAsync(this, request, new CancellationSignal(),
                ContextCompat.getMainExecutor(this),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse result) {
                        Credential credencial = result.getCredential();
                        if (credencial instanceof CustomCredential
                                && GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(credencial.getType())) {
                            GoogleIdTokenCredential google = GoogleIdTokenCredential.createFrom(
                                    ((CustomCredential) credencial).getData());
                            vm.loginConGoogle(google.getIdToken());
                        } else {
                            vm.googleFallo(false);
                        }
                    }

                    @Override
                    public void onError(@NonNull GetCredentialException e) {
                        Log.e(TAG, "Google: " + e.getClass().getSimpleName() + " " + e.getMessage());
                        vm.googleFallo(e instanceof GetCredentialCancellationException);
                    }
                });
    }

    // Muestra el diálogo del sistema para leer la huella
    private void mostrarHuella(String subtitulo, Cipher cipher, BiometricPrompt.AuthenticationCallback callback) {
        BiometricPrompt prompt = new BiometricPrompt(this, ContextCompat.getMainExecutor(this), callback);
        BiometricPrompt.PromptInfo info = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Casa de las Tortas")
                .setSubtitle(subtitulo)
                .setNegativeButtonText("Usar contraseña")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                .build();
        prompt.authenticate(info, new BiometricPrompt.CryptoObject(cipher));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (acelerometro != null) {
            sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    // Shake → avisa al VM, que pide limpiar los campos (misma técnica de detección que Inmobiliaria)
    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];
        float aceleracion = (float) Math.sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH;

        if (aceleracion > UMBRAL_SHAKE) {
            long ahora = System.currentTimeMillis();
            if (ahora - ultimoShake > 2000) {
                ultimoShake = ahora;
                vm.alSacudir();
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }
}
