package es.upm.miw.bantumi.datos;

import android.content.Context;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class JuegoRepositorio {

    private final Context context;
    private final String filename = "juego.json";

    public JuegoRepositorio(Context context) {
        this.context = context.getApplicationContext();
    }

    /**
     * Guarda el contenido JSON en el archivo privado de la aplicación.
     * Retorna true si el guardado tuvo éxito, false en caso de error.
     */
    public boolean guardar(String json) {
        try (FileOutputStream fos = context.openFileOutput(filename, Context.MODE_PRIVATE)) {
            fos.write(json.getBytes(StandardCharsets.UTF_8));
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Recupera el contenido JSON como String.
     * Si el archivo no existe o ocurre un error retorna null.
     */
    public String recuperar() {
        File file = new File(context.getFilesDir(), filename);
        if (!file.exists()) {
            return null;
        }
        try (FileInputStream fis = context.openFileInput(filename);
             InputStreamReader isr = new InputStreamReader(fis, StandardCharsets.UTF_8);
             BufferedReader br = new BufferedReader(isr)) {

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Elimina el archivo y devuelve true si la eliminación tuvo éxito.
     */
    public boolean excluir() {
        File file = new File(context.getFilesDir(), filename);
        return file.exists() && file.delete();
    }
}
