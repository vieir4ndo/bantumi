package es.upm.miw.bantumi.ui.actividades;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.snackbar.Snackbar;

import java.util.Locale;

import es.upm.miw.bantumi.datos.JuegoRepositorio;
import es.upm.miw.bantumi.datos.Resultado;
import es.upm.miw.bantumi.datos.ResultadoRepositorio;
import es.upm.miw.bantumi.ui.fragmentos.FinalAlertDialog;
import es.upm.miw.bantumi.R;
import es.upm.miw.bantumi.dominio.logica.JuegoBantumi;
import es.upm.miw.bantumi.ui.viewmodel.BantumiViewModel;

import androidx.preference.PreferenceManager;

public class MainActivity extends AppCompatActivity {

    protected final String LOG_TAG = "MiW";
    public JuegoBantumi juegoBantumi;
    private BantumiViewModel bantumiVM;
    int numInicialSemillas;
    private SharedPreferences sharedPrefs;
    private ResultadoRepositorio resultadoRepositorio;
    private JuegoRepositorio mRepository;
    private boolean player1FirsTurn;
    private String activePlayerColor;
    private String cellColor;
    private String backgroundColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        resultadoRepositorio = new ResultadoRepositorio(getApplication());

        mRepository = new JuegoRepositorio(getApplication());

        sharedPrefs = PreferenceManager.getDefaultSharedPreferences(this);
        updatePreferences();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Instancia el ViewModel y el juego, y asigna observadores a los huecos
        numInicialSemillas = getResources().getInteger(R.integer.intNumInicialSemillas);
        bantumiVM = new ViewModelProvider(this).get(BantumiViewModel.class);
        juegoBantumi = new JuegoBantumi(bantumiVM, player1FirsTurn ? JuegoBantumi.Turno.turnoJ1 : JuegoBantumi.Turno.turnoJ2, numInicialSemillas);
        crearObservadores();
    }

    /**
     * Crea y subscribe los observadores asignados a las posiciones del tablero.
     * Si se modifica el contenido del tablero -> se actualiza la vista.
     */
    private void crearObservadores() {
        for (int i = 0; i < JuegoBantumi.NUM_POSICIONES; i++) {
            int finalI = i;
            bantumiVM.getNumSemillas(i).observe(    // Huecos y almacenes
                    this,
                    new Observer<Integer>() {
                        @Override
                        public void onChanged(Integer integer) {
                            mostrarValor(finalI, juegoBantumi.getSemillas(finalI));
                        }
                    });
        }
        bantumiVM.getTurno().observe(   // Turno
                this,
                new Observer<JuegoBantumi.Turno>() {
                    @Override
                    public void onChanged(JuegoBantumi.Turno turno) {
                        marcarTurno(juegoBantumi.turnoActual());
                    }
                }
        );
    }

    /**
     * Indica el turno actual cambiando el color del texto
     *
     * @param turnoActual turno actual
     */
    private void marcarTurno(@NonNull JuegoBantumi.Turno turnoActual) {
        TextView tvJugador1 = findViewById(R.id.tvPlayer1);
        TextView tvJugador2 = findViewById(R.id.tvPlayer2);
        switch (turnoActual) {
            case turnoJ1:
                tvJugador1.setTextColor(getColor(R.color.white));
                tvJugador1.setBackgroundColor(Color.parseColor(activePlayerColor));
                tvJugador2.setTextColor(getColor(R.color.black));
                tvJugador2.setBackgroundColor(Color.parseColor(sharedPrefs.getString("pref_background_color", "#FFFFFF")));
                break;
            case turnoJ2:
                tvJugador1.setTextColor(getColor(R.color.black));
                tvJugador1.setBackgroundColor(Color.parseColor(sharedPrefs.getString("pref_background_color", "#FFFFFF")));
                tvJugador2.setTextColor(getColor(R.color.white));
                tvJugador2.setBackgroundColor(Color.parseColor(activePlayerColor));
                break;
            default:
                tvJugador1.setTextColor(getColor(R.color.black));
                tvJugador2.setTextColor(getColor(R.color.black));
        }
    }

    /**
     * Muestra el valor <i>valor</i> en la posición <i>pos</i>
     *
     * @param pos posición a actualizar
     * @param valor valor a mostrar
     */
    private void mostrarValor(int pos, int valor) {
        String num2digitos = String.format(Locale.getDefault(), "%02d", pos);
        // Los identificadores de los huecos tienen el formato casilla_XX
        int idBoton = getResources().getIdentifier("casilla_" + num2digitos, "id", getPackageName());
        if (0 != idBoton) {
            TextView viewHueco = findViewById(idBoton);
            viewHueco.setText(String.valueOf(valor));
        }
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);
        getMenuInflater().inflate(R.menu.opciones_menu, menu);
        return true;
    }

    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId())
        {
            case R.id.opcAjustes:
                startActivity(new Intent(this, SettingsActivity.class));
                return true;

            case R.id.opcAcercaDe:
                new AlertDialog.Builder(this)
                        .setTitle(R.string.aboutTitle)
                        .setMessage(R.string.aboutMessage)
                        .setPositiveButton(android.R.string.ok, null)
                        .setNegativeButton(android.R.string.cancel, null)
                        .show();
                return true;

            case R.id.opcMejoresResultados:
                startActivity(new Intent(this, BestResultsActivity.class));
                return true;

            case R.id.opcRecuperarPartida:
                String serializedGame = mRepository.recuperar();

                if (serializedGame != null) {
                    if (juegoBantumi.estaEnEstadoInicial()){
                        applyStoredGame(serializedGame);
                    }
                    else {
                        new AlertDialog.Builder(this)
                                .setTitle(R.string.txtMatchAlreadyStored)
                                .setMessage(R.string.txtWouldLikeToRecoverMatch)
                                .setPositiveButton(android.R.string.ok, (dialog, which) -> applyStoredGame(serializedGame))
                                .setNegativeButton(android.R.string.cancel, null)
                                .show();
                    }
                } else {
                    Snackbar.make(
                            findViewById(android.R.id.content),
                            getString(R.string.txtNoStoredMatch),
                            Snackbar.LENGTH_LONG
                    ).show();
                }
                return true;

            case R.id.opcGuardarPartida:
                String serializedGameToStore = juegoBantumi.serializa();
                String serializedGameStored = mRepository.recuperar();

                if (serializedGameStored != null) {
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle(R.string.txtMatchAlreadyStored)
                            .setMessage(R.string.txtWouldYouLikeToOverride)
                            .setPositiveButton(android.R.string.ok,
                                    (dialog, which) -> {
                                        mRepository.guardar(serializedGameToStore);
                                        Snackbar.make(
                                                findViewById(android.R.id.content),
                                                getString(R.string.textMatchUpdated),
                                                Snackbar.LENGTH_LONG
                                        ).show();
                                    })
                            .setNegativeButton(android.R.string.cancel, null)
                            .show();
                } else {
                    boolean guardado = mRepository.guardar(serializedGameToStore);
                    if (!guardado) {
                        Snackbar.make(
                                findViewById(android.R.id.content),
                                getString(R.string.txtErrorStoringMatch),
                                Snackbar.LENGTH_LONG
                        ).show();
                    }
                    else {
                        Snackbar.make(
                                findViewById(android.R.id.content),
                                getString(R.string.textMatchStored),
                                Snackbar.LENGTH_LONG
                        ).show();
                    }
                }
                return true;

            case R.id.opcReiniciarPartida:
                new AlertDialog.Builder(this)
                        .setTitle(R.string.textRestartMatch)
                        .setMessage(R.string.textConfirmRestartMessage)
                        .setPositiveButton(android.R.string.ok,
                                (dialog, which) -> {
                                    juegoBantumi.reiniciar(player1FirsTurn ? JuegoBantumi.Turno.turnoJ1 : JuegoBantumi.Turno.turnoJ2);
                                    Snackbar.make(
                                            findViewById(android.R.id.content),
                                            getString(R.string.txtMatchRestarted),
                                            Snackbar.LENGTH_LONG
                                    ).show();
                                })
                        .setNegativeButton(android.R.string.cancel, null)
                        .show();
                return true;

            case R.id.opcBorrarPartida:
                String storedGame = mRepository.recuperar();
                if (storedGame != null) {
                    new AlertDialog.Builder(this)
                            .setTitle(R.string.txtDeleteStoredMatch)
                            .setMessage(R.string.txtConfirmDeleteStoredMatch)
                            .setPositiveButton(android.R.string.ok,
                                    (dialog, which) -> {
                                        boolean deleted = mRepository.excluir();
                                        if (deleted) {
                                            Snackbar.make(
                                                    findViewById(android.R.id.content),
                                                    getString(R.string.txtStoredMatchDeleted),
                                                    Snackbar.LENGTH_LONG
                                            ).show();
                                        } else {
                                            Snackbar.make(
                                                    findViewById(android.R.id.content),
                                                    getString(R.string.txtErrorDeletingStoredMatch),
                                                    Snackbar.LENGTH_LONG
                                            ).show();
                                        }
                                    })
                            .setNegativeButton(android.R.string.cancel, null)
                            .show();
                } else {
                    Snackbar.make(
                            findViewById(android.R.id.content),
                            getString(R.string.txtNoStoredMatchToDelete),
                            Snackbar.LENGTH_LONG
                    ).show();
                }
                return true;

            default:
                Snackbar.make(
                        findViewById(android.R.id.content),
                        getString(R.string.txtSinImplementar),
                        Snackbar.LENGTH_LONG
                ).show();
        }
        return true;
    }

    /**
     * Aplica el estado del juego almacenado
     *
     * @param serializedGame representación serializada del juego
     */
    private void applyStoredGame(String serializedGame) {
        juegoBantumi.deserializa(serializedGame);
        Snackbar.make(findViewById(android.R.id.content),
                getString(R.string.textMatchRecovered),
                Snackbar.LENGTH_LONG).show();
    }
    /**
     * Acción que se ejecuta al pulsar sobre cualquier hueco
     *
     * @param v Vista pulsada (hueco)
     */
    public void huecoPulsado(@NonNull View v) {
        String resourceName = getResources().getResourceEntryName(v.getId()); // pXY
        int num = Integer.parseInt(resourceName.substring(resourceName.length() - 2));
        Log.i(LOG_TAG, "huecoPulsado(" + resourceName + ") num=" + num);
        switch (juegoBantumi.turnoActual()) {
            case turnoJ1:
                Log.i(LOG_TAG, "* Juega Jugador");
                juegoBantumi.jugar(num);
                break;
            case turnoJ2:
                Log.i(LOG_TAG, "* Juega Computador");
                juegoBantumi.juegaComputador();
                break;
            default:    // JUEGO TERMINADO
                finJuego();
        }
        if (juegoBantumi.juegoTerminado()) {
            finJuego();
        }
    }

    /**
     * El juego ha terminado. Volver a jugar?
     */
    private void finJuego() {
        String texto = (juegoBantumi.getSemillas(6) > 6 * numInicialSemillas)
                ? "Gana Jugador 1"
                : "Gana Jugador 2";
        if (juegoBantumi.getSemillas(6) == 6 * numInicialSemillas) {
            texto = "¡¡¡ EMPATE !!!";
        }

        Resultado r = new Resultado(
                sharedPrefs.getString("pref_player1_name", getString(R.string.txtPlayer1)),
                sharedPrefs.getString("pref_player2_name", getString(R.string.txtPlayer2)),
                System.currentTimeMillis(),
                juegoBantumi.getSemillas(6),
                juegoBantumi.getSemillas(13)
        );
        resultadoRepositorio.insert(r);

        new FinalAlertDialog(texto).show(getSupportFragmentManager(), "ALERT_DIALOG");
    }

    @Override
    protected void onResume() {
        super.onResume();
        updatePreferences();
    }

    /**
     * Actualiza las preferencias de la aplicación
     */
    private void updatePreferences() {
        String defaultP1 = getString(R.string.txtPlayer1);
        String defaultP2 = getString(R.string.txtPlayer2);

        TextView jugador1TextView = findViewById(R.id.tvPlayer1);
        jugador1TextView.setText(sharedPrefs.getString("pref_player1_name", defaultP1));

        TextView jugador2TextView = findViewById(R.id.tvPlayer2);
        jugador2TextView.setText(sharedPrefs.getString("pref_player2_name", defaultP2));

        player1FirsTurn = "1".equals(sharedPrefs.getString("pref_player_starts", "1"));

        activePlayerColor = sharedPrefs.getString("pref_active_player_color", "#ff33b5e5");

        backgroundColor = sharedPrefs.getString("pref_background_color", "#FFFFFF");
        RelativeLayout l = findViewById(R.id.main);
        l.setBackgroundColor(Color.parseColor(backgroundColor));

        cellColor = sharedPrefs.getString("pref_cell_color", "#FFFF00");
        int[] positions = {0,1,2,3,4,5,7,8,9,10,11,12};
        for (int pos : positions) {
            String name = String.format(Locale.getDefault(), "casilla_%02d", pos);
            int id = getResources().getIdentifier(name, "id", getPackageName());
            if (id != 0) {
                Button b = findViewById(id);
                if (b != null) {
                    b.setBackgroundColor(Color.parseColor(cellColor));
                }
            }
        }
    }
}