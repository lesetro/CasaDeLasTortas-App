package com.trabajopractico.casatortas.ui.util;

import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * LiveData para avisos que se usan UNA sola vez: un mensaje (Toast), navegar a otra
 * pantalla, abrir otra app, cerrar la pantalla.
 *
 * - Entrega cada valor una sola vez: si la pantalla se recrea (girar el celular, volver
 *   atrás) no repite el Toast ni vuelve a navegar.
 * - Ignora null: el ViewModel decide si hay algo para mostrar; si publica, la vista
 *   simplemente lo muestra, sin preguntar "si no es null".
 *
 * El ViewModel lo usa igual que un MutableLiveData (setValue / postValue).
 */
public class Evento<T> extends MutableLiveData<T> {

    // true cuando hay un valor nuevo que todavía no se entregó
    private final AtomicBoolean pendiente = new AtomicBoolean(false);

    @Override
    public void observe(@NonNull LifecycleOwner owner, @NonNull Observer<? super T> observer) {
        super.observe(owner, valor -> {
            if (pendiente.compareAndSet(true, false)) {
                observer.onChanged(valor);
            }
        });
    }

    @Override
    public void setValue(T valor) {
        if (valor == null) return; // nunca se entrega un aviso vacío
        pendiente.set(true);
        super.setValue(valor);
    }
    // postValue termina llamando a setValue en el hilo principal, así que también pasa por acá.
}
