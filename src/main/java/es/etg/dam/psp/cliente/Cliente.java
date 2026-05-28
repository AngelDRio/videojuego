package es.etg.dam.psp.cliente;

import es.etg.dam.psp.exception.ClienteException;
import es.etg.dam.psp.partida.Partida;
import es.etg.dam.psp.servidor.Servidor;
import es.etg.dam.psp.common.Conexion;
import es.etg.dam.psp.util.LogUtil;

import java.util.logging.Level;
import java.util.logging.Logger;
import java.net.Socket;


public class Cliente {

    private static final String LOG = "cliente.log";
    private static final int POSI_NOMBRE = 0;

    public static void main(String[] args) throws Exception {

        Logger logger = null;

        try (Socket socket = new Socket(Servidor.HOST, Servidor.PUERTO)) {

            logger = LogUtil.crear(LOG);

            String nombre = args[POSI_NOMBRE];
            Conexion.enviar(nombre, socket);

            for(int i = 0; i < Partida.NUM_RONDAS; i++){
                String mensaje = Conexion.recibir(socket);
                LogUtil.escribir(logger, Level.SEVERE, mensaje );
            }
            

        } catch (Exception e) {
            LogUtil.escribirError(logger, Level.SEVERE, e.getMessage(), e);
            throw new ClienteException(e.getMessage(), e);
        }
    }
}