package com.trabajopractico.casatortas.fcm;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.trabajopractico.casatortas.R;
import com.trabajopractico.casatortas.modelo.DeviceTokenRequest;
import com.trabajopractico.casatortas.request.ApiClient;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Recibe el token del dispositivo y los mensajes push de FCM.
public class MiFirebaseMessagingService extends FirebaseMessagingService {

    private static final String CANAL_ID = "tortas_canal";
    private static final String TAG = "FCM";

    // Se llama cuando FCM asigna/rota el token del dispositivo.
    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d(TAG, "Nuevo token FCM: " + token);
        enviarTokenAlBackend(token);
    }

    // Manda el token a tu servidor (solo si hay sesión iniciada).
    private void enviarTokenAlBackend(String token) {
        String jwt = ApiClient.tokenBearer(this);
        if (jwt == null) return; // sin sesión, se reenvía cuando el usuario loguee
        ApiClient.MiServicioCasaTortas api = ApiClient.getServicio();
        Call<ResponseBody> call = api.registrarDeviceToken(jwt, new DeviceTokenRequest(token));

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                Log.d(TAG, "Token registrado en el backend: " + response.code());
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Log.d(TAG, "No se pudo registrar el token", t);
            }
        });
    }

    // Llega un mensaje push → mostramos la notificación.
    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        String titulo = "Casa de las Tortas";
        String cuerpo = "Tenés una novedad en tu pedido";

        if (remoteMessage.getNotification() != null) {
            if (remoteMessage.getNotification().getTitle() != null)
                titulo = remoteMessage.getNotification().getTitle();
            if (remoteMessage.getNotification().getBody() != null)
                cuerpo = remoteMessage.getNotification().getBody();
        } else if (remoteMessage.getData().containsKey("mensaje")) {
            cuerpo = remoteMessage.getData().get("mensaje");
        }

        mostrarNotificacion(titulo, cuerpo);
    }

    private void mostrarNotificacion(String titulo, String cuerpo) {
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        // Crear el canal si hace falta (la app puede estar cerrada cuando llega el push)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(
                    CANAL_ID, "Notificaciones de tortas", NotificationManager.IMPORTANCE_HIGH);
            canal.setDescription("Alertas de pedidos y pagos");
            manager.createNotificationChannel(canal);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CANAL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(titulo)
                .setContentText(cuerpo)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        manager.notify((int) System.currentTimeMillis(), builder.build());
    }
}
