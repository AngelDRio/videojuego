package es.etg.dam.psp.common;

import es.etg.dam.psp.exception.HashNoCoincideException;
import es.etg.dam.psp.util.CifradoUtil;
import es.etg.dam.psp.util.HashUtil;

import java.io.DataOutputStream;
import java.io.DataInputStream;
import java.net.Socket;

public class Conexion {

    public static void enviar(String mensaje, Socket socket) throws Exception {
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());

        String hash = HashUtil.convertirSHA256(mensaje);
        String cifrado = CifradoUtil.cifrar(mensaje, CifradoUtil.PASS);

        out.writeUTF(hash);
        out.writeUTF(cifrado);
        out.flush();
    }

    public static String recibir(Socket socket) throws Exception {
        DataInputStream in = new DataInputStream(socket.getInputStream());

        String hashRecibido = in.readUTF();
        String mensajeCifrado = in.readUTF();

        String mensaje = CifradoUtil.descifrar(mensajeCifrado, CifradoUtil.PASS);
        String hashCalculado = HashUtil.convertirSHA256(mensaje);

        if (!hashRecibido.equals(hashCalculado)) {
            throw new HashNoCoincideException(mensaje);
        }
        return mensaje;
    }
}