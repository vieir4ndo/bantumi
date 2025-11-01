package es.upm.miw.bantumi.datos;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;

public class JuegoRepositorio {
    private JuegoDAO mJuegoDao;
    private LiveData<List<Juego>> mJuegos;

    /**
     * Constructor
     *
     * @param application app
     */
    public JuegoRepositorio(Application application) {
        JuegoRoomDatabase db = JuegoRoomDatabase.getDatabase(application);
        mJuegoDao = db.juegoDAO();
        mJuegos = mJuegoDao.getAll();
    }

    public LiveData<List<Juego>> getAllJuegos() {
        return mJuegos;
    }

    public long insert(Juego juego) {
        return mJuegoDao.insert(juego);
    }

    public void updateJuego(long uid, String juegoSerializado) {
        mJuegoDao.updateJuego(uid, juegoSerializado);
    }

    public void deleteAll() {
        mJuegoDao.deleteAll();
    }

    public void deleteJuego(Juego juego)  {
        mJuegoDao.deleteJuego(juego);
    }
}
