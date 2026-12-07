package com.trabajopractico.casatortas.ui.util;

import android.util.Patterns;

import java.util.regex.Pattern;

// Validaciones reutilizables para los formularios (estilo Inmobiliaria).
public class Validaciones {

    // Teléfono: dígitos, +, -, paréntesis y espacios; entre 6 y 20 caracteres.
    private static final Pattern TELEFONO = Pattern.compile("^[0-9+()\\-\\s]{6,20}$");
    // Nombre: letras (con acentos/ñ) y espacios, al menos 3 caracteres.
    private static final Pattern NOMBRE = Pattern.compile("^[A-Za-zÁÉÍÓÚáéíóúÑñ ]{3,}$");
    // DNI: solo dígitos, 7 u 8 (documento argentino).
    private static final Pattern DNI = Pattern.compile("^[0-9]{7,8}$");

    public static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean emailValido(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    public static boolean telefonoValido(String tel) {
        return tel != null && TELEFONO.matcher(tel.trim()).matches();
    }

    public static boolean nombreValido(String nombre) {
        return nombre != null && NOMBRE.matcher(nombre.trim()).matches();
    }

    public static boolean dniValido(String dni) {
        return dni != null && DNI.matcher(dni.trim()).matches();
    }

    public static boolean passwordValida(String pass) {
        return pass != null && pass.length() >= 6;
    }
}
