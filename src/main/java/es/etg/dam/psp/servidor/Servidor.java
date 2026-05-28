package es.etg.dam.psp.servidor;

import es.etg.dam.psp.exception.ServidorException;
import es.etg.dam.psp.common.Conexion;
import es.etg.dam.psp.partida.Partida;
import es.etg.dam.psp.util.LogUtil;

import java.util.logging.Level;
import java.util.logging.Logger;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {

    public static final int PUERTO = 5000;
    public static final String HOST = "localhost";

    private static final String MSG_INICIO = "Servidor escuchando en puerto %d";
    private static final String MSG_ESPERA = "Esperando jugadores...";
    public static final String MSG_OK = "OK";

    private static final String LOG = "servidor.log";

    public static void main(String[] args) throws ServidorException {

        Logger logger = null;

        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {

            logger = LogUtil.crear(LOG);

            LogUtil.escribir(logger, Level.INFO, String.format(MSG_INICIO, PUERTO));

            while (true) {
                Partida partida = new Partida();

                LogUtil.escribir(logger, Level.INFO, MSG_ESPERA);

                for (int i = 0; i < Partida.NUM_JUGADORES; i++) {
                    Socket socket = serverSocket.accept();

                    String nombre = Conexion.recibir(socket);

                    Conexion.enviar(MSG_OK, socket);

                    partida.registrarJugador(nombre, socket);
                }

                Thread hiloPartida = new Thread(partida);
                hiloPartida.start();
            }

        } catch (Exception e) {
            LogUtil.escribirError(logger, Level.SEVERE, e.getMessage(), e);
            throw new ServidorException(e.getMessage(), e);
        }
    }
}