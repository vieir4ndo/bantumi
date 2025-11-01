package es.upm.miw.bantumi.datos;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = Juego.TABLA)
public class Juego {
    static public final String TABLA = "juegos";

    @PrimaryKey(autoGenerate = true)
    protected int uid;

    protected String juegoSerializado;

    public Juego(String juegoSerializado) {
        this.juegoSerializado = juegoSerializado;
    }

    public int getUid() {
        return uid;
    }

    public void setUid(int uid) {
        this.uid = uid;
    }

    public String getJuegoSerializado() {
        return juegoSerializado;
    }

    public void setJuegoSerializado(String juegoSerializado) {
        this.juegoSerializado = juegoSerializado;
    }
}