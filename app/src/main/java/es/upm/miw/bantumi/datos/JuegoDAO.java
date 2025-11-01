package es.upm.miw.bantumi.datos;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface JuegoDAO {
    @Query("SELECT * FROM " + Juego.TABLA)
    LiveData<List<Juego>> getAll();

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(Juego juego);

    @Query("DELETE FROM " + Juego.TABLA)
    void deleteAll();

    @Delete
    void deleteJuego(Juego juego);

    @Query("UPDATE " + Juego.TABLA + " SET juegoSerializado = :juegoSerializado WHERE uid = :uid")
    void updateJuego(long uid, String juegoSerializado);
}
