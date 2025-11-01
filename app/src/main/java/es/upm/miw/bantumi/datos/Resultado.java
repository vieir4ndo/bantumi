package es.upm.miw.bantumi.datos;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Date;

@Entity(tableName = Resultado.TABLA)
public class Resultado {
    static public final String TABLA = "resultados";

    @PrimaryKey(autoGenerate = true)
    protected int uid;
    protected String nombreJugador1;
    protected String nombreJugador2;
    protected long fecha;
    protected int puntuacionJugador1;
    protected int puntuacionJugador2;

    public Resultado(String nombreJugador1, String nombreJugador2, long fecha, int puntuacionJugador1, int puntuacionJugador2) {
        this.nombreJugador1 = nombreJugador1;
        this.nombreJugador2 = nombreJugador2;
        this.fecha = fecha;
        this.puntuacionJugador1 = puntuacionJugador1;
        this.puntuacionJugador2 = puntuacionJugador2;
    }

    public int getUid() {
        return uid;
    }

    public String getNombreJugador1() {
        return nombreJugador1;
    }

    public String getNombreJugador2() {
        return nombreJugador2;
    }

    public long getFecha() {
        return fecha;
    }

    public Date getFechaAsDate() {
        Date date = new Date(fecha);
        return date;
    }

    public int getPuntuacionJugador1() {
        return puntuacionJugador1;
    }

    public int getPuntuacionJugador2() {
        return puntuacionJugador2;
    }

    @NonNull
    @Override
    public String toString() {
        return "Nombre Jugador 1: " + nombreJugador1 + "\n" +
                "Nombre Jugador 2: " + nombreJugador2 + "\n" +
                "Fecha: " + getFechaAsDate().toString() + "\n" +
                "Puntuación Jugador 1: " + puntuacionJugador1 + "\n" +
                "Puntuación Jugador 2: " + puntuacionJugador2 + "\n";
    }
}
