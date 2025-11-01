package es.upm.miw.bantumi.datos;

import androidx.lifecycle.LiveData;

import java.util.List;

public class ResultadoRepositorio {
    private ResultadoDAO mResultadoDao;

    private LiveData<List<Resultado>> mResultados;

    /**
     * Constructor
     *
     * @param application app
     */
    public ResultadoRepositorio(android.app.Application application) {
        ResultadoRoomDatabase db = ResultadoRoomDatabase.getDatabase(application);
        mResultadoDao = db.resultadoDAO();
        mResultados = mResultadoDao.getBestResults();
    }

    public LiveData<List<Resultado>> getBestResults() {
        return mResultados;
    }

    public long insert(Resultado resultado) {
        return mResultadoDao.insert(resultado);
    }

    public void deleteAll() {
        mResultadoDao.deleteAll();
    }

    public void deleteResultado(Resultado resultado)  {
        mResultadoDao.deleteResultado(resultado);
    }
}
