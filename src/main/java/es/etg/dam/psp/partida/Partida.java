package es.etg.dam.psp.partida;

import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

import es.etg.dam.psp.common.Conexion;
import es.etg.dam.psp.exception.PartidaException;
import es.etg.dam.psp.util.LogUtil;

public class Partida implements Runnable {

    public static final int TIEMPO_ESPERA_INICIO = 2000;
    public static final int TIEMPO_ESPERA_PUNTOS = 500;

    public static final int NUM_MIN = 1;

    public static final String MSG_NOTIFICACION_AVANCE = "%s|%s: %d puntos";
    public static final String MSG_VICTORIA = "%s --> RONDA %d: PUNTOS CONSEGUIDOS: %d ENHORABUENA, HAS GANADO";
    public static final String MSG_DERROTA = "%s --> RONDA %d: PUNTOS CONSEGUIDOS: %d GAME OVER";

    public static final int MAX_PUNTOS_ENTREGADOS = 100;

    public static final int NUM_JUGADORES = 2;
    public static final int NUM_RONDAS = 6;

    private static final String LOG = "partida.log";

    private static final String MSG_CONTADOR_PARTIDAS = "Partidas totales: %d";

    private List<Jugador> jugadores;

    Logger logger = null;

    public Partida() {
        jugadores = new ArrayList<>();
    }

    public void registrarJugador(String nombre, Socket socket) {
        jugadores.add(new Jugador(nombre, socket));
    }

    @Override
    public void run() {
        try {

            jugar();
            logger = LogUtil.crear(LOG);
            Contador.contar();
            LogUtil.escribir(logger, Level.INFO, String.format(MSG_CONTADOR_PARTIDAS, Contador.getPartidas()));

        } catch (Exception e) {
            throw new PartidaException(e.getMessage(), e);
        }
    }

    private void jugar() throws Exception {

        for (int ronda = 1; ronda < NUM_RONDAS; ronda++) {

            Thread.sleep(TIEMPO_ESPERA_INICIO);

            Jugador ganador = null;

            for (int i = 0; i < NUM_JUGADORES; i++) {

                Jugador jugadorActual = jugadores.get(i);
                recibirPuntos(jugadorActual);

                Thread.sleep(TIEMPO_ESPERA_PUNTOS);
            }

            ganador = comprobarGanador(jugadores);

            finalizarJuego(ganador, ronda);
        }
    }

    private void recibirPuntos(Jugador jugador) {
        int puntos = generarPuntos(NUM_MIN, MAX_PUNTOS_ENTREGADOS);

        jugador.setPuntos(puntos);
    }

    private int generarPuntos(int min, int max) {
        Random random = new Random();
        return random.nextInt(max - min + NUM_MIN) + min;
    }

    private Jugador comprobarGanador(List<Jugador> jugadores) {

        int puntosJugadorActual = 0;
        int puntosJugadorMaximo = 0;
        Jugador jugadorGanador = null;

        for (int i = 0; i < NUM_JUGADORES; i++) {

            Jugador jugadorActual = jugadores.get(i);
            puntosJugadorActual = jugadorActual.getPuntos();

            if (puntosJugadorActual > puntosJugadorMaximo) {
                puntosJugadorMaximo = puntosJugadorActual;

                jugadorGanador = jugadorActual;
            }
        }
        return jugadorGanador;
    }

    private void finalizarJuego(Jugador ganador, int ronda) throws Exception {

        for (Jugador jugador : jugadores) {
            String mensaje = (jugador == ganador)
                    ? String.format(MSG_VICTORIA, jugador.getNombre(), ronda, jugador.getPuntos())
                    : String.format(MSG_DERROTA, jugador.getNombre(), ronda, jugador.getPuntos());
            Conexion.enviar(mensaje, jugador.getSocket());
        }
    }
}
