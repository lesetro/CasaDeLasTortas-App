package com.trabajopractico.casatortas.ui.local;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

// Patrón del ejemplo ejemploarchivo2 de clase:
// DataOutputStream/DataInputStream sobre getFilesDir()
public class ComprobanteStorage {

    private static final String TAG = "ComprobanteStorage";
    private static final String ARCHIVO_DAT = "comprobantes.dat";

    private final Context context;

    public ComprobanteStorage(Context context) {
        this.context = context;
    }

    // Copia la imagen del Uri a un archivo local en getFilesDir()
    public void guardarCopiaImagen(Uri uri, int idVenta) {
        try {
            InputStream is = context.getContentResolver().openInputStream(uri);
            File destino = new File(context.getFilesDir(), "comprobante_" + idVenta + ".jpg");
            FileOutputStream fos = new FileOutputStream(destino);

            byte[] buffer = new byte[4096];
            int leidos;
            while ((leidos = is.read(buffer)) != -1) {
                fos.write(buffer, 0, leidos);
            }
            fos.flush();
            fos.close();
            is.close();
            Log.d(TAG, "Imagen guardada: " + destino.getAbsolutePath());
        } catch (Exception e) {
            Log.e(TAG, "Error al guardar imagen: " + e.getMessage());
        }
    }

    // Anexa un registro al archivo comprobantes.dat usando DataOutputStream
    // Patrón exacto de la materia: writeInt / writeUTF / writeDouble
    public void registrar(int idVenta, String fecha, double monto, String estado) {
        File archivo = new File(context.getFilesDir(), ARCHIVO_DAT);
        try {
            // true = append (no sobreescribir)
            DataOutputStream dos = new DataOutputStream(new FileOutputStream(archivo, true));
            dos.writeInt(idVenta);
            dos.writeUTF(fecha);
            dos.writeDouble(monto);
            dos.writeUTF(estado);
            dos.close();
            Log.d(TAG, "Registro guardado para venta " + idVenta);
        } catch (Exception e) {
            Log.e(TAG, "Error al registrar: " + e.getMessage());
        }
    }

    // Lee todos los registros del archivo usando DataInputStream
    // Lee hasta EOFException (sin centinela, patrón de la materia)
    public List<ComprobanteLocal> leerRegistros() {
        List<ComprobanteLocal> lista = new ArrayList<>();
        File archivo = new File(context.getFilesDir(), ARCHIVO_DAT);
        if (!archivo.exists()) return lista;

        try {
            DataInputStream dis = new DataInputStream(new FileInputStream(archivo));
            while (true) {
                try {
                    int idVenta = dis.readInt();
                    String fecha = dis.readUTF();
                    double monto = dis.readDouble();
                    String estado = dis.readUTF();
                    lista.add(new ComprobanteLocal(idVenta, fecha, monto, estado,
                            getArchivoImagen(idVenta).getAbsolutePath()));
                } catch (EOFException eof) {
                    break; // fin del archivo
                }
            }
            dis.close();
        } catch (Exception e) {
            Log.e(TAG, "Error al leer registros: " + e.getMessage());
        }
        return lista;
    }

    // Devuelve el File de la imagen local guardada para una venta
    public File getArchivoImagen(int idVenta) {
        return new File(context.getFilesDir(), "comprobante_" + idVenta + ".jpg");
    }
}
