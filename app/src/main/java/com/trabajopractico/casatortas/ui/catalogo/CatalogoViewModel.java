package com.trabajopractico.casatortas.ui.catalogo;

import android.app.Application;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.trabajopractico.casatortas.modelo.AgregarItemRequest;
import com.trabajopractico.casatortas.modelo.Torta;
import com.trabajopractico.casatortas.request.ApiClient;
import com.trabajopractico.casatortas.ui.util.DetectorSacudida;
import com.trabajopractico.casatortas.ui.util.Evento;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CatalogoViewModel extends AndroidViewModel {

    private MutableLiveData<List<Torta>> listaTortas;
    private MutableLiveData<String> mensajeMutable;
    private MutableLiveData<Integer> visibilidadCarga;
    private MutableLiveData<String> rangoMinTexto;
    private MutableLiveData<String> rangoMaxTexto;
    private MutableLiveData<Boolean> cerrarBuscador;

    public CatalogoViewModel(@NonNull Application application) {
        super(application);
    }

    // ── Buscador (panel inferior) ──

    // Mínimo y máximo que completa un nivel de precio (Bajo/Medio/Alto)
    public LiveData<String> getRangoMinTexto() {
        if (rangoMinTexto == null) rangoMinTexto = new MutableLiveData<>();
        return rangoMinTexto;
    }

    public LiveData<String> getRangoMaxTexto() {
        if (rangoMaxTexto == null) rangoMaxTexto = new MutableLiveData<>();
        return rangoMaxTexto;
    }

    // true = el filtro se aplicó y el panel se puede cerrar (evento)
    public LiveData<Boolean> getCerrarBuscador() {
        if (cerrarBuscador == null) cerrarBuscador = new Evento<>();
        return cerrarBuscador;
    }

    // El usuario eligió un nivel de precio: se completa mínimo y máximo con su rango
    public void elegirNivel(int nivel) {
        double[] rango = rangoPorNivel(nivel);
        if (rango == null) {
            mensajeMutable.setValue("Todavía se está cargando el catálogo");
            return;
        }
        rangoMinTexto.setValue(String.valueOf(Math.round(rango[0])));
        rangoMaxTexto.setValue(String.valueOf(Math.round(rango[1])));
    }

    // Botón Buscar: recibe lo que escribió el usuario, lo valida y aplica el filtro
    public void buscarDesdePanel(String termino, String textoMin, String textoMax) {
        double min, max;
        try {
            min = textoMin.trim().isEmpty() ? 0 : Double.parseDouble(textoMin.trim());
            max = textoMax.trim().isEmpty() ? Double.MAX_VALUE : Double.parseDouble(textoMax.trim());
        } catch (NumberFormatException e) {
            mensajeMutable.setValue("Ingresá precios válidos (solo números)");
            return;
        }
        if (min > max) {
            mensajeMutable.setValue("El mínimo no puede ser mayor que el máximo");
            return;
        }
        aplicarFiltros(termino.trim(), min, max);
        cerrarBuscador.setValue(true);
    }

    // Botón Limpiar: vuelve al catálogo completo
    public void limpiarFiltros() {
        rangoMinTexto.setValue("");
        rangoMaxTexto.setValue("");
        obtenerListaTortas();
    }

    // ── Sacudida del celular ── la vista pasa los valores del acelerómetro y el VM decide
    private final DetectorSacudida detectorSacudida = new DetectorSacudida();

    public void alMoverse(float x, float y, float z) {
        if (detectorSacudida.esSacudida(x, y, z)) refrescarPorSacudida();
    }

    // Sacudir el celular: recarga el catálogo y avisa
    private void refrescarPorSacudida() {
        obtenerListaTortas();
        mensajeMutable.setValue("Catálogo actualizado");
    }

    public LiveData<List<Torta>> getListaTortas() {
        if (listaTortas == null) {
            listaTortas = new MutableLiveData<>();
        }
        return listaTortas;
    }

    public LiveData<String> getMensaje() {
        if (mensajeMutable == null) {
            mensajeMutable = new Evento<>();
        }
        return mensajeMutable;
    }

    // VISIBLE mientras se espera al servidor
    public LiveData<Integer> getVisibilidadCarga() {
        if (visibilidadCarga == null) visibilidadCarga = new MutableLiveData<>(View.GONE);
        return visibilidadCarga;
    }

    // Agrega una torta al carrito directamente desde el catálogo ("comprar en la principal")
    public void agregarAlCarrito(int tortaId) {
        String token = ApiClient.tokenBearer(getApplication());
        AgregarItemRequest body = new AgregarItemRequest(tortaId, 1);
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ResponseBody> call = api.agregarAlCarrito(token, body);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                mensajeMutable.postValue(response.isSuccessful()
                        ? "Torta agregada al carrito"
                        : "Error al agregar al carrito");
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable throwable) {
                Log.d("ErrorTorta", "Error al agregar al carrito", throwable);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }

    // Obtiene el catalogo de tortas disponibles
    public void obtenerListaTortas() {
        visibilidadCarga.setValue(View.VISIBLE);
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<List<Torta>> call = api.getTortasDisponibles();

        call.enqueue(new Callback<List<Torta>>() {
            @Override
            public void onResponse(Call<List<Torta>> call, Response<List<Torta>> response) {
                visibilidadCarga.postValue(View.GONE);
                if (response.isSuccessful()) {
                    listaTortas.postValue(response.body());
                    guardarPrecios(response.body());
                } else {
                    mensajeMutable.postValue("No se obtuvieron tortas");
                }
            }

            @Override
            public void onFailure(Call<List<Torta>> call, Throwable throwable) {
                visibilidadCarga.postValue(View.GONE);
                Log.d("ErrorTorta", "Error al obtener tortas", throwable);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }

    // ── Niveles de precio (Bajo / Medio / Alto) del buscador ──
    // Se calculan con los precios reales del catálogo completo: se ordenan y se parten en
    // tres tercios. Así los rangos se ajustan solos si los vendedores cambian los precios.
    public static final int NIVEL_BAJO = 0, NIVEL_MEDIO = 1, NIVEL_ALTO = 2;
    private final List<Double> preciosCatalogo = new java.util.ArrayList<>();

    private void guardarPrecios(List<Torta> tortas) {
        if (tortas == null) return;
        synchronized (preciosCatalogo) {
            preciosCatalogo.clear();
            for (Torta t : tortas) preciosCatalogo.add(t.getPrecio());
            java.util.Collections.sort(preciosCatalogo);
        }
    }

    /**
     * Devuelve {mínimo, máximo} del nivel pedido, o null si todavía no se cargó el catálogo.
     * Bajo = tercio más barato · Medio = tercio del medio · Alto = tercio más caro.
     */
    public double[] rangoPorNivel(int nivel) {
        synchronized (preciosCatalogo) {
            int n = preciosCatalogo.size();
            if (n == 0) return null;
            double min = preciosCatalogo.get(0);
            double max = preciosCatalogo.get(n - 1);
            if (n < 3) return new double[]{min, max}; // muy pocas tortas: un solo rango
            double corte1 = preciosCatalogo.get(n / 3);       // empieza el tercio medio
            double corte2 = preciosCatalogo.get((2 * n) / 3); // empieza el tercio caro
            switch (nivel) {
                case NIVEL_BAJO:  return new double[]{min, Math.max(min, corte1 - 1)};
                case NIVEL_MEDIO: return new double[]{corte1, Math.max(corte1, corte2 - 1)};
                default:          return new double[]{corte2, max};
            }
        }
    }

    // Busca tortas por termino (nombre o descripcion)
    public void buscar(String termino) {
        visibilidadCarga.setValue(View.VISIBLE);
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<List<Torta>> call = api.buscarTortas(termino);

        call.enqueue(new Callback<List<Torta>>() {
            @Override
            public void onResponse(Call<List<Torta>> call, Response<List<Torta>> response) {
                visibilidadCarga.postValue(View.GONE);
                if (response.isSuccessful()) {
                    listaTortas.postValue(response.body());
                } else {
                    mensajeMutable.postValue("No se encontraron tortas");
                }
            }

            @Override
            public void onFailure(Call<List<Torta>> call, Throwable throwable) {
                visibilidadCarga.postValue(View.GONE);
                Log.d("ErrorTorta", "Error en la búsqueda", throwable);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }

    // Filtra por rango de precio (el backend resuelve min/max)
    public void buscarPorPrecio(double min, double max) {
        visibilidadCarga.setValue(View.VISIBLE);
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<List<Torta>> call = api.buscarPorPrecio(min, max);

        call.enqueue(new Callback<List<Torta>>() {
            @Override
            public void onResponse(Call<List<Torta>> call, Response<List<Torta>> response) {
                visibilidadCarga.postValue(View.GONE);
                if (response.isSuccessful()) {
                    listaTortas.postValue(response.body());
                } else {
                    mensajeMutable.postValue("No hay tortas en ese rango de precio");
                }
            }

            @Override
            public void onFailure(Call<List<Torta>> call, Throwable throwable) {
                visibilidadCarga.postValue(View.GONE);
                Log.d("ErrorTorta", "Error al filtrar por precio", throwable);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }

    // Filtro combinado: por nombre (si hay término) y por rango de precio (client-side).
    public void aplicarFiltros(String termino, double min, double max) {
        visibilidadCarga.setValue(View.VISIBLE);
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<List<Torta>> call = (termino != null && !termino.trim().isEmpty())
                ? api.buscarTortas(termino.trim())
                : api.getTortasDisponibles();

        call.enqueue(new Callback<List<Torta>>() {
            @Override
            public void onResponse(Call<List<Torta>> call, Response<List<Torta>> response) {
                visibilidadCarga.postValue(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    java.util.List<Torta> filtradas = new java.util.ArrayList<>();
                    for (Torta t : response.body()) {
                        if (t.getPrecio() >= min && t.getPrecio() <= max) filtradas.add(t);
                    }
                    listaTortas.postValue(filtradas);
                    if (filtradas.isEmpty())
                        mensajeMutable.postValue("No hay tortas con esos filtros");
                } else {
                    mensajeMutable.postValue("No se encontraron tortas");
                }
            }

            @Override
            public void onFailure(Call<List<Torta>> call, Throwable throwable) {
                visibilidadCarga.postValue(View.GONE);
                Log.d("ErrorTorta", "Error al aplicar filtros", throwable);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }

    // Filtra por categoria. "Todas" vuelve al catalogo completo.
    public void filtrarPorCategoria(String categoria) {
        if (categoria == null || categoria.equalsIgnoreCase("Todas")) {
            obtenerListaTortas();
            return;
        }
        visibilidadCarga.setValue(View.VISIBLE);
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<List<Torta>> call = api.getTortasPorCategoria(categoria);

        call.enqueue(new Callback<List<Torta>>() {
            @Override
            public void onResponse(Call<List<Torta>> call, Response<List<Torta>> response) {
                visibilidadCarga.postValue(View.GONE);
                if (response.isSuccessful()) {
                    listaTortas.postValue(response.body());
                } else {
                    mensajeMutable.postValue("No hay tortas en esta categoría");
                }
            }

            @Override
            public void onFailure(Call<List<Torta>> call, Throwable throwable) {
                visibilidadCarga.postValue(View.GONE);
                Log.d("ErrorTorta", "Error al filtrar", throwable);
                mensajeMutable.postValue("Error de conexión");
            }
        });
    }
}
