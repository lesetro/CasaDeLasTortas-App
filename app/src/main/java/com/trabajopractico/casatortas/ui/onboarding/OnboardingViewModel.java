package com.trabajopractico.casatortas.ui.onboarding;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trabajopractico.casatortas.R;
import com.trabajopractico.casatortas.ui.util.Evento;

import java.util.ArrayList;
import java.util.List;

public class OnboardingViewModel extends AndroidViewModel {

    // Se guarda en datos.xml (las mismas SharedPreferences que el token)
    private static final String SP_FILE = "datos.xml";
    private static final String SP_KEY_ONBOARDING = "onboarding_visto";

    private MutableLiveData<List<OnboardingItem>> items;
    private MutableLiveData<Integer> paginaActual;
    private MutableLiveData<Integer> textoBoton;
    private MutableLiveData<Boolean> irAlLogin;
    private MutableLiveData<List<Integer>> dots;

    public OnboardingViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<OnboardingItem>> getItems() {
        if (items == null) items = new MutableLiveData<>();
        return items;
    }

    public LiveData<Integer> getPaginaActual() {
        if (paginaActual == null) paginaActual = new MutableLiveData<>(0);
        return paginaActual;
    }

    // "SIGUIENTE" o, en la última página, "COMENZAR"
    public LiveData<Integer> getTextoBoton() {
        if (textoBoton == null) textoBoton = new MutableLiveData<>(R.string.onboarding_siguiente);
        return textoBoton;
    }

    // Un drawable por página: el de la página actual va marcado (activo)
    public LiveData<List<Integer>> getDots() {
        if (dots == null) dots = new MutableLiveData<>();
        return dots;
    }

    // true = pasar al login (evento)
    public LiveData<Boolean> getIrAlLogin() {
        if (irAlLogin == null) irAlLogin = new Evento<>();
        return irAlLogin;
    }

    // La bienvenida se muestra una sola vez: si ya se vio, se va directo al login
    public void iniciar() {
        if (prefs().getBoolean(SP_KEY_ONBOARDING, false)) {
            irAlLogin.setValue(true);
            return;
        }
        items.setValue(crearItems());
        dots.setValue(armarDots(0));
    }

    // El usuario deslizó a otra página
    public void paginaCambio(int posicion) {
        paginaActual.setValue(posicion);
        dots.setValue(armarDots(posicion));
        boolean ultima = posicion == crearItems().size() - 1;
        textoBoton.setValue(ultima ? R.string.onboarding_comenzar : R.string.onboarding_siguiente);
    }

    // Botón SIGUIENTE / COMENZAR: avanza una página o, en la última, termina la bienvenida
    public void siguiente() {
        int actual = paginaActual.getValue() != null ? paginaActual.getValue() : 0;
        if (actual < crearItems().size() - 1) {
            paginaCambio(actual + 1);
        } else {
            prefs().edit().putBoolean(SP_KEY_ONBOARDING, true).apply();
            irAlLogin.setValue(true);
        }
    }

    // Lista de puntitos: activo en la página actual, inactivo en las demás
    private List<Integer> armarDots(int posicion) {
        List<Integer> lista = new ArrayList<>();
        for (int i = 0; i < crearItems().size(); i++) {
            lista.add(i == posicion ? R.drawable.bg_dot_activo : R.drawable.bg_dot_inactivo);
        }
        return lista;
    }

    // Las 4 páginas de bienvenida (imagen local, título y texto)
    private List<OnboardingItem> crearItems() {
        List<OnboardingItem> lista = new ArrayList<>();
        lista.add(new OnboardingItem(R.drawable.ic_logo_t,
                "Casa de las Tortas",
                "Descubrí las mejores tortas artesanales de vendedores locales"));
        lista.add(new OnboardingItem(R.drawable.torta_fab,
                "Tortas Artesanales",
                "Hechas con amor por vendedores locales"));
        lista.add(new OnboardingItem(R.drawable.artesano_torta,
                "Apoyá Local",
                "Conectá con vendedores de tu comunidad y apoyá sus negocios"));
        lista.add(new OnboardingItem(R.drawable.torta_fab,
                "Descubrí y Disfrutá",
                "Explorá, elegí tu favorita y disfrutá momentos únicos"));
        return lista;
    }

    private SharedPreferences prefs() {
        return getApplication().getSharedPreferences(SP_FILE, Context.MODE_PRIVATE);
    }
}
