package es.upm.miw.bantumi.ui.actividades;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import es.upm.miw.bantumi.R;
import es.upm.miw.bantumi.datos.Resultado;
import es.upm.miw.bantumi.datos.ResultadoRepositorio;
import es.upm.miw.bantumi.ui.adapters.BestResultsAdapter;

public class BestResultsActivity extends AppCompatActivity {

    private ResultadoRepositorio resultadoRepositorio;
    private List<Resultado> mCachedResultados;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_best_results);

        resultadoRepositorio = new ResultadoRepositorio(getApplication());

        RecyclerView rv = findViewById(R.id.rvBestResults);
        rv.setLayoutManager(new LinearLayoutManager(this));

        resultadoRepositorio.getBestResults().observe(this, new Observer<List<Resultado>>() {
            @Override
            public void onChanged(List<Resultado> resultados) {
                mCachedResultados = resultados;

                List<String> items = new ArrayList<>();
                if (resultados != null) {
                    for (Resultado r : resultados) {
                        items.add(r.toString());
                    }
                }

                if (resultados == null || resultados.isEmpty()) {
                    items.add(getString(R.string.txtNoRegistersFound));
                }

                BestResultsAdapter adapter = new BestResultsAdapter(items);
                rv.setAdapter(adapter);
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            androidx.core.graphics.Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void borrarResultados(View view) {
        if (mCachedResultados != null) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.txtYouAreAboutToDeleteBestResults)
                    .setMessage(R.string.txtAreYouSureOfDeletingResults)
                    .setPositiveButton(android.R.string.ok,
                            (dialog, which) -> {
                                resultadoRepositorio.deleteAll();
                                Snackbar.make(
                                        findViewById(android.R.id.content),
                                        getString(R.string.txtBestResultsDeleted),
                                        Snackbar.LENGTH_LONG
                                ).show();
                            })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        }else {
            Snackbar.make(
                    findViewById(android.R.id.content),
                    getString(R.string.txtNoRegistersToDelete),
                    Snackbar.LENGTH_LONG
            ).show();
        }
    }
}