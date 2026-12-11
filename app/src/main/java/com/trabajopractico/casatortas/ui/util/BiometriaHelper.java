package com.trabajopractico.casatortas.ui.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import androidx.biometric.BiometricManager;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.X509EncodedKeySpec;

import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;

// Ingreso con huella.
// Al ingresar con contraseña, la app la guarda CIFRADA con la clave PÚBLICA de un par RSA
// del Android Keystore (cifrar no pide huella). Para descifrarla hace falta la clave
// PRIVADA, que solo se libera después de autenticarse con la huella
// (BiometricPrompt + CryptoObject). Nunca queda la contraseña en texto plano.
// Si se registra una huella nueva en el celular, Android invalida la clave privada
// y se vuelve a guardar en el próximo ingreso con contraseña.
public class BiometriaHelper {

    private static final String KEYSTORE = "AndroidKeyStore";
    private static final String ALIAS = "casatortas_huella";
    private static final String TRANSFORMACION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";
    // El Keystore solo admite MGF1 con SHA-1 para OAEP: se fija igual al cifrar y descifrar
    private static final OAEPParameterSpec OAEP = new OAEPParameterSpec(
            "SHA-256", "MGF1", MGF1ParameterSpec.SHA1, PSource.PSpecified.DEFAULT);

    // SharedPreferences propias (huella.xml), separadas de las del token (datos.xml)
    private static final String SP_FILE = "huella";
    private static final String SP_EMAIL = "email";
    private static final String SP_DATOS = "datos";

    // ¿El celular tiene lector de huella y al menos una huella cargada?
    public static boolean disponible(Context context) {
        return BiometricManager.from(context)
                .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                == BiometricManager.BIOMETRIC_SUCCESS;
    }

    // ¿Hay datos guardados para ingresar con huella? Hacen falta las dos cosas:
    // la contraseña cifrada (preferencias) y la clave del Keystore que la descifra.
    // Si quedaron datos sin clave (por ejemplo, tras reinstalar la app), se borran
    // y no se ofrece la huella hasta el próximo ingreso con contraseña.
    public static boolean estaActivada(Context context) {
        SharedPreferences sp = prefs(context);
        boolean hayDatos = sp.contains(SP_DATOS) && sp.contains(SP_EMAIL);
        if (hayDatos && !existeClave()) {
            desactivar(context);
            return false;
        }
        return hayDatos;
    }

    // ¿Existe el par de claves en el Android Keystore de este celular?
    private static boolean existeClave() {
        try {
            KeyStore ks = KeyStore.getInstance(KEYSTORE);
            ks.load(null);
            return ks.containsAlias(ALIAS);
        } catch (Exception e) {
            return false;
        }
    }

    public static String emailGuardado(Context context) {
        return prefs(context).getString(SP_EMAIL, "");
    }

    // Guarda email + contraseña cifrada (sin pedir huella). Se llama tras un login OK.
    public static void guardar(Context context, String email, String password) throws Exception {
        Cipher cipher = Cipher.getInstance(TRANSFORMACION);
        cipher.init(Cipher.ENCRYPT_MODE, clavePublica(), OAEP);
        byte[] cifrado = cipher.doFinal(password.getBytes(StandardCharsets.UTF_8));
        prefs(context).edit()
                .putString(SP_EMAIL, email)
                .putString(SP_DATOS, Base64.encodeToString(cifrado, Base64.NO_WRAP))
                .apply();
    }

    // Cipher para INGRESAR (descifrar). Se le pasa al BiometricPrompt.
    // Lanza KeyPermanentlyInvalidatedException si se registró una huella nueva en el celular.
    public static Cipher cipherParaDescifrar() throws Exception {
        KeyStore ks = KeyStore.getInstance(KEYSTORE);
        ks.load(null);
        PrivateKey privada = (PrivateKey) ks.getKey(ALIAS, null);
        Cipher cipher = Cipher.getInstance(TRANSFORMACION);
        cipher.init(Cipher.DECRYPT_MODE, privada, OAEP);
        return cipher;
    }

    // Devuelve la contraseña descifrada (el cipher ya fue desbloqueado con la huella)
    public static String leerPassword(Context context, Cipher cipherAutenticado) throws Exception {
        byte[] cifrado = Base64.decode(prefs(context).getString(SP_DATOS, ""), Base64.NO_WRAP);
        return new String(cipherAutenticado.doFinal(cifrado), StandardCharsets.UTF_8);
    }

    // Borra los datos guardados y el par de claves del Keystore
    public static void desactivar(Context context) {
        prefs(context).edit().remove(SP_EMAIL).remove(SP_DATOS).apply();
        try {
            KeyStore ks = KeyStore.getInstance(KEYSTORE);
            ks.load(null);
            if (ks.containsAlias(ALIAS)) ks.deleteEntry(ALIAS);
        } catch (Exception ignored) { }
    }

    // ── Keystore ──

    // Clave pública del par (se crea si no existe). Se copia a una clave "común"
    // para cifrar sin las restricciones del Keystore (la pública no es secreta).
    private static PublicKey clavePublica() throws Exception {
        KeyStore ks = KeyStore.getInstance(KEYSTORE);
        ks.load(null);
        if (!ks.containsAlias(ALIAS)) {
            KeyPairGenerator generador = KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_RSA, KEYSTORE);
            generador.initialize(new KeyGenParameterSpec.Builder(ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setKeySize(2048)
                    .setDigests(KeyProperties.DIGEST_SHA256, KeyProperties.DIGEST_SHA1)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_RSA_OAEP)
                    // La clave privada solo se usa tras autenticarse con huella
                    .setUserAuthenticationRequired(true)
                    .setUserAuthenticationParameters(0, KeyProperties.AUTH_BIOMETRIC_STRONG)
                    // Huella nueva en el celular → la clave deja de servir
                    .setInvalidatedByBiometricEnrollment(true)
                    .build());
            generador.generateKeyPair();
        }
        PublicKey publica = ks.getCertificate(ALIAS).getPublicKey();
        return KeyFactory.getInstance(publica.getAlgorithm())
                .generatePublic(new X509EncodedKeySpec(publica.getEncoded()));
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(SP_FILE, Context.MODE_PRIVATE);
    }
}
