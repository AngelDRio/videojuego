package es.etg.dam.psp.partida;

import java.net.Socket;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Jugador {

    private String nombre;
    private int puntos;
    private Socket socket;

    public Jugador(String nombre, Socket socket) {
        this.nombre = nombre;
        this.socket = socket;
    }
}