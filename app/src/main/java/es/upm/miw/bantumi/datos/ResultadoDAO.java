package es.upm.miw.bantumi.datos;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ResultadoDAO {
    @Query("SELECT * FROM " + Resultado.TABLA)
    LiveData<List<Resultado>> getAll();

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(Resultado resultado);

    @Query("DELETE FROM " + Resultado.TABLA)
    void deleteAll();

    @Delete
    void deleteResultado(Resultado resultado);
}
